package com.discover.authorization.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.discover.authorization.dto.PaymentRefundRequest;
import com.discover.authorization.dto.PaymentRefundResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.AuthorizationHold;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.LedgerEntry;
import com.discover.authorization.entity.PaymentRefund;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.AuthorizationHoldRepository;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.LedgerEntryRepository;
import com.discover.authorization.repository.PaymentRefundRepository;

@Service
public class PaymentRefundService {
    private final AuthorizationRepository authorizationRepository;
    private final AuthorizationHoldRepository holdRepository;
    private final AccountRepository accountRepository;
    private final PaymentRefundRepository refundRepository;
    private final LedgerEntryRepository ledgerRepository;
    private final LedgerService ledgerService;

    public PaymentRefundService(AuthorizationRepository authorizationRepository,
            AuthorizationHoldRepository holdRepository, AccountRepository accountRepository,
            PaymentRefundRepository refundRepository, LedgerEntryRepository ledgerRepository,
            LedgerService ledgerService) {
        this.authorizationRepository = authorizationRepository;
        this.holdRepository = holdRepository;
        this.accountRepository = accountRepository;
        this.refundRepository = refundRepository;
        this.ledgerRepository = ledgerRepository;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public PaymentRefundResponse createRefund(Long authorizationTransactionId,
            PaymentRefundRequest request) {
        if (authorizationTransactionId == null || authorizationTransactionId <= 0) {
            throw new IllegalArgumentException("Authorization transaction ID must be positive");
        }
        if (request == null) throw new IllegalArgumentException("Refund request is required");
        String reference = request.getRefundReference().trim();
        String reason = request.getRefundReason().trim();
        BigDecimal amount = request.getRefundAmount();
        if (reference.isEmpty() || reason.isEmpty()) {
            throw new IllegalArgumentException("Refund reference and reason are required");
        }
        if (amount == null || amount.signum() <= 0 || amount.scale() > 2) {
            throw new IllegalArgumentException("Refund amount must be positive and have at most two decimal places");
        }
        if (refundRepository.existsByRefundReference(reference)) {
            throw new IllegalArgumentException("Duplicate refund reference: " + reference);
        }

        AuthorizationTransaction authorization = authorizationRepository.findById(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Authorization transaction not found: " + authorizationTransactionId));
        if (!"APPROVED".equals(authorization.getAuthorizationStatus())) {
            throw new IllegalArgumentException("Only an approved authorization can be refunded");
        }
        if (authorization.getAccountId() == null) {
            throw new IllegalArgumentException("Authorization has no linked account");
        }

        AuthorizationHold initialHold = holdRepository.findByAuthorizationTransactionId(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException("No hold exists for this authorization"));
        Account account = accountRepository.findByIdForUpdate(authorization.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + authorization.getAccountId()));
        AuthorizationHold hold = holdRepository.findByAuthorizationTransactionIdForUpdate(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException("No hold exists for this authorization"));
        if (!account.getAccountId().equals(initialHold.getAccountId())
                || !account.getAccountId().equals(hold.getAccountId())) {
            throw new IllegalStateException("Authorization hold and account do not match");
        }
        if (!"CAPTURED".equals(hold.getHoldStatus())) {
            throw new IllegalArgumentException("Only a captured payment can be refunded. Hold status: "
                    + hold.getHoldStatus());
        }

        LedgerEntry captureEntry = ledgerRepository.findBySourceTypeAndSourceId("CAPTURE", hold.getHoldId())
                .orElseThrow(() -> new IllegalStateException("Capture ledger entry is missing; refund cannot proceed"));
        BigDecimal capturedAmount = captureEntry.getAmount();
        BigDecimal alreadyRefunded = refundRepository.sumCompletedRefunds(authorizationTransactionId);
        if (alreadyRefunded == null) alreadyRefunded = BigDecimal.ZERO;
        BigDecimal remainingRefundable = capturedAmount.subtract(alreadyRefunded);
        if (amount.compareTo(remainingRefundable) > 0) {
            throw new IllegalArgumentException("Refund amount exceeds remaining refundable amount: "
                    + remainingRefundable);
        }

        PaymentRefund refund = new PaymentRefund();
        refund.setAuthorizationTransactionId(authorizationTransactionId);
        refund.setHoldId(hold.getHoldId());
        refund.setAccountId(account.getAccountId());
        refund.setRefundReference(reference);
        refund.setRefundAmount(amount);
        refund.setRefundReason(reason);
        refund.setRefundStatus("COMPLETED");
        refund.setCreatedAt(LocalDateTime.now());
        PaymentRefund savedRefund = refundRepository.saveAndFlush(refund);

        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        LedgerEntry refundEntry = ledgerService.recordRefund(savedRefund, hold, account);

        return toResponse(savedRefund, account, refundEntry);
    }

    @Transactional(readOnly = true)
    public PaymentRefundResponse getRefund(Long refundId) {
        PaymentRefund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new IllegalArgumentException("Refund not found: " + refundId));
        Account account = accountRepository.findById(refund.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + refund.getAccountId()));
        LedgerEntry entry = ledgerRepository.findBySourceTypeAndSourceId("REFUND", refund.getRefundId())
                .orElseThrow(() -> new IllegalStateException("Refund ledger entry is missing"));
        return toResponse(refund, account, entry);
    }

    @Transactional(readOnly = true)
    public List<PaymentRefundResponse> getRefundsForAuthorization(Long authorizationTransactionId) {
        return refundRepository.findByAuthorizationTransactionIdOrderByCreatedAtDesc(authorizationTransactionId)
                .stream().map(refund -> {
                    Account account = accountRepository.findById(refund.getAccountId())
                            .orElseThrow(() -> new IllegalArgumentException("Account not found: " + refund.getAccountId()));
                    LedgerEntry entry = ledgerRepository.findBySourceTypeAndSourceId("REFUND", refund.getRefundId())
                            .orElseThrow(() -> new IllegalStateException("Refund ledger entry is missing"));
                    return toResponse(refund, account, entry);
                }).toList();
    }

    private PaymentRefundResponse toResponse(PaymentRefund refund, Account account, LedgerEntry entry) {
        return new PaymentRefundResponse(refund.getRefundId(), refund.getAuthorizationTransactionId(),
                refund.getHoldId(), refund.getAccountId(), refund.getRefundReference(),
                refund.getRefundAmount(), account.getCurrencyCode(), refund.getRefundStatus(),
                refund.getRefundReason(), entry.getLedgerEntryId(), account.getBalance(), refund.getCreatedAt());
    }
}
