
package com.discover.authorization.dispute.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.discover.authorization.dispute.dto.AddEvidenceRequest;
import com.discover.authorization.dispute.dto.CreateDisputeRequest;
import com.discover.authorization.dispute.dto.DisputeActionRequest;
import com.discover.authorization.dispute.dto.ResolveDisputeRequest;

import com.discover.authorization.dispute.entity.Chargeback;
import com.discover.authorization.dispute.entity.DisputeCase;
import com.discover.authorization.dispute.entity.DisputeEvidence;
import com.discover.authorization.dispute.entity.DisputeStatusHistory;

import com.discover.authorization.dispute.repository.ChargebackRepository;
import com.discover.authorization.dispute.repository.DisputeCaseRepository;
import com.discover.authorization.dispute.repository.DisputeEvidenceRepository;
import com.discover.authorization.dispute.repository.DisputeStatusHistoryRepository;

import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.LedgerEntryRepository;

@Service
public class DisputeService {

    private static final Set<String> REASONS = Set.of(
            "FRAUD",
            "DUPLICATE",
            "INCORRECT_AMOUNT",
            "GOODS_NOT_RECEIVED",
            "GOODS_NOT_AS_DESCRIBED",
            "CREDIT_NOT_PROCESSED",
            "OTHER"
    );

    private final DisputeCaseRepository disputes;
    private final DisputeEvidenceRepository evidence;
    private final DisputeStatusHistoryRepository history;
    private final ChargebackRepository chargebacks;
    private final AuthorizationRepository authorizations;
    private final LedgerEntryRepository ledger;

    public DisputeService(
            DisputeCaseRepository disputes,
            DisputeEvidenceRepository evidence,
            DisputeStatusHistoryRepository history,
            ChargebackRepository chargebacks,
            AuthorizationRepository authorizations,
            LedgerEntryRepository ledger) {

        this.disputes = disputes;
        this.evidence = evidence;
        this.history = history;
        this.chargebacks = chargebacks;
        this.authorizations = authorizations;
        this.ledger = ledger;
    }

    // ---------------------------------------------------------
    // 1. CREATE DISPUTE
    // ---------------------------------------------------------

    @Transactional
    public DisputeCase create(CreateDisputeRequest request) {

        if (request.getAuthorizationTransactionId() == null
                || request.getDisputedAmount() == null
                || request.getDisputedAmount().compareTo(BigDecimal.ZERO) <= 0) {

            throw bad(
                    "Authorization ID and a positive disputed amount are required");
        }

        if (request.getReasonCode() == null
                || !REASONS.contains(
                        request.getReasonCode().trim().toUpperCase(Locale.ROOT))) {

            throw bad("Unsupported reasonCode. Allowed: " + REASONS);
        }

        if (request.getCardholderExplanation() == null
                || request.getCardholderExplanation().isBlank()) {

            throw bad("cardholderExplanation is required");
        }

        AuthorizationTransaction authorization =
                authorizations.findById(
                        request.getAuthorizationTransactionId())
                        .orElseThrow(() ->
                                missing("Authorization transaction not found"));

        // Only approved transactions can be disputed.
        if (!"APPROVED".equalsIgnoreCase(
                authorization.getAuthorizationStatus())) {

            throw bad("Only approved authorizations can be disputed");
        }

        /*
         * IMPORTANT FIX:
         *
         * Check using authorizationTransactionId.
         *
         * Do not use sourceId here.
         * sourceId identifies the source record (hold ID = 6).
         * authorizationTransactionId identifies the payment (ID = 21).
         */
        boolean captureExists =
                ledger.existsByAuthorizationTransactionIdAndSourceTypeAndEntryType(
                        authorization.getAuthorizationTransactionId(),
                        "CAPTURE",
                        "DEBIT");

        if (!captureExists) {
            throw bad(
                    "A capture ledger entry is required before a dispute can be opened");
        }

        // Prevent duplicate disputes for the same authorization.
        if (disputes.existsByAuthorizationTransactionId(
                authorization.getAuthorizationTransactionId())) {

            throw bad(
                    "A dispute already exists for this authorization transaction");
        }

        // Disputed amount cannot exceed the original transaction amount.
        if (request.getDisputedAmount().compareTo(
                authorization.getTransactionAmount()) > 0) {

            throw bad(
                    "Disputed amount cannot exceed original transaction amount");
        }

        // Currency must match the original transaction.
        if (request.getCurrencyCode() != null
                && !request.getCurrencyCode().equalsIgnoreCase(
                        authorization.getCurrencyCode())) {

            throw bad("Dispute currency must match transaction currency");
        }

        // Create dispute case.
        DisputeCase dispute = new DisputeCase();

        dispute.setDisputeReference(
                "DSP-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 12)
                        .toUpperCase(Locale.ROOT));

        dispute.setAuthorizationTransactionId(
                authorization.getAuthorizationTransactionId());

        dispute.setTransactionReference(
                authorization.getTransactionReference());

        dispute.setDisputedAmount(request.getDisputedAmount());

        dispute.setCurrencyCode(authorization.getCurrencyCode());

        dispute.setReasonCode(
                request.getReasonCode().trim().toUpperCase(Locale.ROOT));

        dispute.setCardholderExplanation(
                request.getCardholderExplanation().trim());

        dispute.setStatus("OPEN");

        dispute = disputes.save(dispute);

        // Record initial dispute history.
        record(
                dispute,
                null,
                "OPEN",
                "CARDHOLDER",
                "Dispute created");

        // Create chargeback record.
        Chargeback chargeback = new Chargeback();

        chargeback.setDisputeId(dispute.getDisputeId());

        chargeback.setChargebackReference(
                "CB-" + UUID.randomUUID()
                        .toString()
                        .substring(0, 12)
                        .toUpperCase(Locale.ROOT));

        chargeback.setChargebackAmount(dispute.getDisputedAmount());

        chargeback.setStatus("INITIATED");

        chargebacks.save(chargeback);

        return dispute;
    }

    // ---------------------------------------------------------
    // 2. ADD EVIDENCE
    // ---------------------------------------------------------

    @Transactional
    public DisputeEvidence addEvidence(
            Long disputeId,
            AddEvidenceRequest request) {

        DisputeCase dispute = get(disputeId);

        if (!Set.of("OPEN", "EVIDENCE_SUBMITTED")
                .contains(dispute.getStatus())) {

            throw bad(
                    "Evidence can only be added while dispute is OPEN or EVIDENCE_SUBMITTED");
        }

        if (request.getSubmittedBy() == null
                || request.getSubmittedBy().isBlank()
                || request.getEvidenceType() == null
                || request.getEvidenceType().isBlank()
                || request.getDescription() == null
                || request.getDescription().isBlank()) {

            throw bad(
                    "submittedBy, evidenceType and description are required");
        }

        DisputeEvidence item = new DisputeEvidence();

        item.setDisputeId(disputeId);

        item.setSubmittedBy(
                request.getSubmittedBy().trim().toUpperCase(Locale.ROOT));

        item.setEvidenceType(
                request.getEvidenceType().trim().toUpperCase(Locale.ROOT));

        item.setDescription(request.getDescription().trim());

        item.setDocumentReference(request.getDocumentReference());

        return evidence.save(item);
    }

    // ---------------------------------------------------------
    // 3. SUBMIT EVIDENCE / REPRESENTMENT
    // ---------------------------------------------------------

    @Transactional
    public DisputeCase submitEvidence(
            Long disputeId,
            DisputeActionRequest request) {

        DisputeCase dispute = get(disputeId);

        if (!"OPEN".equals(dispute.getStatus())) {
            throw bad("Only OPEN disputes can be submitted for review");
        }

        if (evidence.findByDisputeIdOrderBySubmittedAtAsc(disputeId)
                .isEmpty()) {

            throw bad(
                    "At least one evidence item is required before submission");
        }

        String actor = actor(
                request == null ? null : request.getActor(),
                "MERCHANT");

        String oldStatus = dispute.getStatus();

        dispute.setStatus("EVIDENCE_SUBMITTED");

        dispute = disputes.save(dispute);

        Chargeback chargeback = chargebacks.findByDisputeId(disputeId)
                .orElseThrow(() -> missing("Chargeback record not found"));

        chargeback.setStatus("REPRESENTMENT_SUBMITTED");

        chargebacks.save(chargeback);

        record(
                dispute,
                oldStatus,
                dispute.getStatus(),
                actor,
                request == null ? null : request.getNotes());

        return dispute;
    }

    // ---------------------------------------------------------
    // 4. START DISPUTE REVIEW
    // ---------------------------------------------------------

    @Transactional
    public DisputeCase startReview(
            Long disputeId,
            DisputeActionRequest request) {

        DisputeCase dispute = get(disputeId);

        if (!"EVIDENCE_SUBMITTED".equals(dispute.getStatus())) {
            throw bad(
                    "Only EVIDENCE_SUBMITTED disputes can enter review");
        }

        String oldStatus = dispute.getStatus();

        dispute.setStatus("UNDER_REVIEW");

        dispute = disputes.save(dispute);

        Chargeback chargeback = chargebacks.findByDisputeId(disputeId)
                .orElseThrow(() -> missing("Chargeback record not found"));

        chargeback.setStatus("UNDER_REVIEW");

        chargebacks.save(chargeback);

        record(
                dispute,
                oldStatus,
                dispute.getStatus(),
                actor(
                        request == null ? null : request.getActor(),
                        "NETWORK_REVIEWER"),
                request == null ? null : request.getNotes());

        return dispute;
    }

    // ---------------------------------------------------------
    // 5. RESOLVE DISPUTE
    // ---------------------------------------------------------

    @Transactional
    public DisputeCase resolve(
            Long disputeId,
            ResolveDisputeRequest request) {

        DisputeCase dispute = get(disputeId);

        if (!"UNDER_REVIEW".equals(dispute.getStatus())) {
            throw bad(
                    "Dispute must be UNDER_REVIEW before resolution");
        }

        if (request == null || request.getOutcome() == null) {
            throw bad("outcome is required");
        }

        String outcome = request.getOutcome()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!Set.of(
                "WON_BY_MERCHANT",
                "LOST_BY_MERCHANT",
                "REJECTED").contains(outcome)) {

            throw bad(
                    "outcome must be WON_BY_MERCHANT, LOST_BY_MERCHANT or REJECTED");
        }

        if (request.getResolution() == null
                || request.getResolution().isBlank()) {

            throw bad("resolution explanation is required");
        }

        String oldStatus = dispute.getStatus();

        dispute.setStatus(outcome);

        dispute.setResolution(request.getResolution().trim());

        dispute.setResolvedAt(LocalDateTime.now());

        dispute = disputes.save(dispute);

        Chargeback chargeback = chargebacks.findByDisputeId(disputeId)
                .orElseThrow(() -> missing("Chargeback record not found"));

        chargeback.setStatus(outcome);

        chargebacks.save(chargeback);

        record(
                dispute,
                oldStatus,
                outcome,
                actor(request.getActor(), "NETWORK_REVIEWER"),
                request.getResolution());

        return dispute;
    }

    // ---------------------------------------------------------
    // 6. GET DISPUTE
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public DisputeCase get(Long disputeId) {

        return disputes.findById(disputeId)
                .orElseThrow(() -> missing("Dispute not found"));
    }

    // ---------------------------------------------------------
    // 7. GET ALL DISPUTES
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public List<DisputeCase> all() {

        return disputes.findAll();
    }

    // ---------------------------------------------------------
    // 8. GET DISPUTE EVIDENCE
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public List<DisputeEvidence> evidence(Long disputeId) {

        get(disputeId);

        return evidence.findByDisputeIdOrderBySubmittedAtAsc(disputeId);
    }

    // ---------------------------------------------------------
    // 9. GET DISPUTE HISTORY
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public List<DisputeStatusHistory> history(Long disputeId) {

        get(disputeId);

        return history.findByDisputeIdOrderByChangedAtAsc(disputeId);
    }

    // ---------------------------------------------------------
    // 10. GET CHARGEBACK
    // ---------------------------------------------------------

    @Transactional(readOnly = true)
    public Chargeback chargeback(Long disputeId) {

        get(disputeId);

        return chargebacks.findByDisputeId(disputeId)
                .orElseThrow(() -> missing("Chargeback not found"));
    }

    // ---------------------------------------------------------
    // PRIVATE HELPER METHODS
    // ---------------------------------------------------------

    private void record(
            DisputeCase dispute,
            String fromStatus,
            String toStatus,
            String actor,
            String notes) {

        DisputeStatusHistory item = new DisputeStatusHistory();

        item.setDisputeId(dispute.getDisputeId());

        item.setFromStatus(fromStatus);

        item.setToStatus(toStatus);

        item.setChangedBy(actor);

        item.setNotes(notes);

        history.save(item);
    }

    private String actor(String value, String fallback) {

        return value == null || value.isBlank()
                ? fallback
                : value.trim();
    }

    private ResponseStatusException bad(String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message);
    }

    private ResponseStatusException missing(String message) {

        return new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                message);
    }
}
