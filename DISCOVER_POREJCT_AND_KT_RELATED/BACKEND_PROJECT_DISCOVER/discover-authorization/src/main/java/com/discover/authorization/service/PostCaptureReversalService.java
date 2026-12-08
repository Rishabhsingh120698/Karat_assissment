package com.discover.authorization.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.discover.authorization.dto.PostCaptureReversalRequest;
import com.discover.authorization.dto.PostCaptureReversalResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.AuthorizationHold;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.LedgerEntry;
import com.discover.authorization.entity.PostCaptureReversal;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.AuthorizationHoldRepository;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.LedgerEntryRepository;
import com.discover.authorization.repository.PaymentRefundRepository;
import com.discover.authorization.repository.PostCaptureReversalRepository;

@Service
public class PostCaptureReversalService {
    private final AuthorizationRepository authorizationRepository;
    private final AuthorizationHoldRepository holdRepository;
    private final AccountRepository accountRepository;
    private final LedgerEntryRepository ledgerRepository;
    private final PaymentRefundRepository refundRepository;
    private final PostCaptureReversalRepository reversalRepository;

    public PostCaptureReversalService(AuthorizationRepository authorizationRepository,
            AuthorizationHoldRepository holdRepository, AccountRepository accountRepository,
            LedgerEntryRepository ledgerRepository, PaymentRefundRepository refundRepository,
            PostCaptureReversalRepository reversalRepository) {
        this.authorizationRepository = authorizationRepository; this.holdRepository = holdRepository;
        this.accountRepository = accountRepository; this.ledgerRepository = ledgerRepository;
        this.refundRepository = refundRepository; this.reversalRepository = reversalRepository;
    }

    @Transactional
    public PostCaptureReversalResponse reverseCapturedPayment(Long authorizationTransactionId,
            PostCaptureReversalRequest request) {
        if (authorizationTransactionId == null || authorizationTransactionId <= 0)
            throw new IllegalArgumentException("Authorization transaction ID must be positive");
        if (request == null || request.getReversalReference() == null || request.getReversalReason() == null)
            throw new IllegalArgumentException("Reversal request, reference and reason are required");
        String reference = request.getReversalReference().trim();
        String reason = request.getReversalReason().trim();
        if (reference.isEmpty() || reason.isEmpty()) throw new IllegalArgumentException("Reversal reference and reason cannot be blank");
        if (reversalRepository.existsByReversalReference(reference)) throw new IllegalArgumentException("Duplicate reversal reference: " + reference);
        if (reversalRepository.existsByAuthorizationTransactionId(authorizationTransactionId))
            throw new IllegalArgumentException("A post-capture reversal already exists for this authorization");

        AuthorizationTransaction authorization = authorizationRepository.findById(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException("Authorization transaction not found: " + authorizationTransactionId));
        if (!"APPROVED".equals(authorization.getAuthorizationStatus()))
            throw new IllegalArgumentException("Only an approved authorization can be reversed after capture");
        AuthorizationHold initialHold = holdRepository.findByAuthorizationTransactionId(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException("No authorization hold exists for this transaction"));

        // All balance-changing operations use account -> hold lock order.
        Account account = accountRepository.findByIdForUpdate(initialHold.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + initialHold.getAccountId()));
        AuthorizationHold hold = holdRepository.findByAuthorizationTransactionIdForUpdate(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException("No authorization hold exists for this transaction"));
        if (!account.getAccountId().equals(hold.getAccountId())) throw new IllegalStateException("Hold and account do not match");
        if (!"CAPTURED".equals(hold.getHoldStatus()))
            throw new IllegalArgumentException("Only a captured hold can be reversed. Current hold status: " + hold.getHoldStatus());

        LedgerEntry capture = ledgerRepository.findBySourceTypeAndSourceId("CAPTURE", hold.getHoldId())
                .orElseThrow(() -> new IllegalStateException("Capture ledger entry is missing"));
        BigDecimal refunded = refundRepository.sumCompletedRefunds(authorizationTransactionId);
        if (refunded == null) refunded = BigDecimal.ZERO;
        BigDecimal captured = capture.getAmount();
        BigDecimal remaining = captured.subtract(refunded);
        if (remaining.signum() <= 0) throw new IllegalArgumentException("No remaining captured amount is available for reversal");

        PostCaptureReversal reversal = new PostCaptureReversal();
        reversal.setAuthorizationTransactionId(authorizationTransactionId);
        reversal.setHoldId(hold.getHoldId()); reversal.setAccountId(account.getAccountId());
        reversal.setReversalReference(reference); reversal.setReversalAmount(remaining);
        reversal.setReversalReason(reason); reversal.setReversalStatus("COMPLETED");
        reversal.setCreatedAt(LocalDateTime.now());
        PostCaptureReversal saved = reversalRepository.saveAndFlush(reversal);

        account.setBalance(account.getBalance().add(remaining));
        accountRepository.save(account);

        LedgerEntry credit = new LedgerEntry();
        credit.setAccountId(account.getAccountId()); credit.setAuthorizationTransactionId(authorizationTransactionId);
        credit.setHoldId(hold.getHoldId()); credit.setEntryReference("POST-CAPTURE-REVERSAL-" + saved.getPostCaptureReversalId());
        credit.setSourceType("POST_CAPTURE_REVERSAL"); credit.setSourceId(saved.getPostCaptureReversalId());
        credit.setEntryType("CREDIT"); credit.setAmount(remaining); credit.setCurrencyCode(account.getCurrencyCode());
        credit.setDescription("Post-capture reversal " + reference + " for authorization " + authorizationTransactionId);
        LedgerEntry savedEntry = ledgerRepository.save(credit);
        return toResponse(saved, captured, refunded, account, savedEntry);
    }

    @Transactional(readOnly = true)
    public PostCaptureReversalResponse getReversal(Long reversalId) {
        PostCaptureReversal reversal = reversalRepository.findById(reversalId)
                .orElseThrow(() -> new IllegalArgumentException("Post-capture reversal not found: " + reversalId));
        Account account = accountRepository.findById(reversal.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + reversal.getAccountId()));
        LedgerEntry entry = ledgerRepository.findBySourceTypeAndSourceId("POST_CAPTURE_REVERSAL", reversalId)
                .orElseThrow(() -> new IllegalStateException("Post-capture reversal ledger entry is missing"));
        LedgerEntry capture = ledgerRepository.findBySourceTypeAndSourceId("CAPTURE", reversal.getHoldId())
                .orElseThrow(() -> new IllegalStateException("Original capture ledger entry is missing"));
        BigDecimal refunded = refundRepository.sumCompletedRefunds(reversal.getAuthorizationTransactionId());
        return toResponse(reversal, capture.getAmount(), refunded == null ? BigDecimal.ZERO : refunded, account, entry);
    }

    @Transactional(readOnly = true)
    public List<PostCaptureReversalResponse> getReversalsForAuthorization(Long authorizationTransactionId) {
        return reversalRepository.findByAuthorizationTransactionIdOrderByCreatedAtDesc(authorizationTransactionId)
                .stream().map(r -> getReversal(r.getPostCaptureReversalId())).toList();
    }

    private PostCaptureReversalResponse toResponse(PostCaptureReversal r, BigDecimal captured, BigDecimal refunded,
            Account account, LedgerEntry entry) {
        return new PostCaptureReversalResponse(r.getPostCaptureReversalId(), r.getAuthorizationTransactionId(),
                r.getHoldId(), r.getAccountId(), r.getReversalReference(), captured, refunded,
                r.getReversalAmount(), account.getCurrencyCode(), r.getReversalStatus(), entry.getLedgerEntryId(),
                account.getBalance(), r.getCreatedAt());
    }
}
