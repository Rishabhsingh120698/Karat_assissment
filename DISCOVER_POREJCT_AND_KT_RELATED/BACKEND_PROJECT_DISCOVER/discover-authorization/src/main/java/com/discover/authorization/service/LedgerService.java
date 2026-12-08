package com.discover.authorization.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.dto.LedgerEntryResponse;
import com.discover.authorization.dto.LedgerSummaryResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.AuthorizationHold;
import com.discover.authorization.entity.LedgerEntry;
import com.discover.authorization.entity.PaymentRefund;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.LedgerEntryRepository;

@Service
public class LedgerService {

    private final LedgerEntryRepository ledgerRepository;
    private final AccountRepository accountRepository;

    public LedgerService(LedgerEntryRepository ledgerRepository,
                         AccountRepository accountRepository) {
        this.ledgerRepository = ledgerRepository;
        this.accountRepository = accountRepository;
    }

    /**
     * Called from captureHold() inside the same database transaction.
     * One CAPTURE source can create only one ledger posting.
     */
    @Transactional
    public LedgerEntryResponse recordCapture(AuthorizationHold hold, Account account) {
        if (hold == null || account == null) {
            throw new IllegalArgumentException("Hold and account are required for ledger posting");
        }
        if (!"CAPTURED".equals(hold.getHoldStatus())) {
            throw new IllegalArgumentException("Only a captured hold can be posted to the ledger");
        }
        if (!account.getAccountId().equals(hold.getAccountId())) {
            throw new IllegalArgumentException("Hold and account do not match");
        }
        if (ledgerRepository.existsBySourceTypeAndSourceId("CAPTURE", hold.getHoldId())) {
            throw new IllegalArgumentException("A ledger entry already exists for this captured hold");
        }

        LedgerEntry entry = new LedgerEntry();
        entry.setAccountId(account.getAccountId());
        entry.setAuthorizationTransactionId(hold.getAuthorizationTransactionId());
        entry.setHoldId(hold.getHoldId());
        entry.setEntryReference("CAPTURE-HOLD-" + hold.getHoldId());
        entry.setSourceType("CAPTURE");
        entry.setSourceId(hold.getHoldId());
        entry.setEntryType("DEBIT");
        entry.setAmount(hold.getHoldAmount());
        entry.setCurrencyCode(account.getCurrencyCode());
        entry.setDescription("Payment capture for authorization transaction "
                + hold.getAuthorizationTransactionId());

        return toResponse(ledgerRepository.save(entry));
    }

    /** Posts the credit side of a completed refund in the caller's transaction. */
    @Transactional
    public LedgerEntry recordRefund(PaymentRefund refund, AuthorizationHold hold, Account account) {
        if (refund == null || hold == null || account == null) {
            throw new IllegalArgumentException("Refund, hold and account are required for ledger posting");
        }
        if (!"COMPLETED".equals(refund.getRefundStatus())) {
            throw new IllegalArgumentException("Only a completed refund can be posted to the ledger");
        }
        if (!account.getAccountId().equals(refund.getAccountId())
                || !account.getAccountId().equals(hold.getAccountId())) {
            throw new IllegalArgumentException("Refund, hold and account do not match");
        }
        if (ledgerRepository.existsBySourceTypeAndSourceId("REFUND", refund.getRefundId())) {
            throw new IllegalArgumentException("A ledger entry already exists for this refund");
        }
        LedgerEntry entry = new LedgerEntry();
        entry.setAccountId(account.getAccountId());
        entry.setAuthorizationTransactionId(refund.getAuthorizationTransactionId());
        entry.setHoldId(hold.getHoldId());
        entry.setEntryReference("REFUND-" + refund.getRefundId());
        entry.setSourceType("REFUND");
        entry.setSourceId(refund.getRefundId());
        entry.setEntryType("CREDIT");
        entry.setAmount(refund.getRefundAmount());
        entry.setCurrencyCode(account.getCurrencyCode());
        entry.setDescription("Refund " + refund.getRefundReference()
                + " for authorization transaction " + refund.getAuthorizationTransactionId());
        return ledgerRepository.save(entry);
    }

    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> getAccountLedger(Long accountId) {
        requireAccount(accountId);
        return ledgerRepository.findByAccountIdOrderByCreatedAtDesc(accountId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public LedgerEntryResponse getLedgerEntry(Long ledgerEntryId) {
        LedgerEntry entry = ledgerRepository.findById(ledgerEntryId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Ledger entry not found: " + ledgerEntryId));
        return toResponse(entry);
    }

    @Transactional(readOnly = true)
    public LedgerSummaryResponse getAccountLedgerSummary(Long accountId) {
        Account account = requireAccount(accountId);
        BigDecimal debits = zeroIfNull(
                ledgerRepository.sumAmountByAccountAndEntryType(accountId, "DEBIT"));
        BigDecimal credits = zeroIfNull(
                ledgerRepository.sumAmountByAccountAndEntryType(accountId, "CREDIT"));

        return new LedgerSummaryResponse(
                account.getAccountId(),
                account.getAccountNumber(),
                account.getCurrencyCode(),
                account.getBalance(),
                debits,
                credits,
                ledgerRepository.countByAccountId(accountId));
    }

    private Account requireAccount(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found: " + accountId));
    }

    private BigDecimal zeroIfNull(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private LedgerEntryResponse toResponse(LedgerEntry entry) {
        return new LedgerEntryResponse(
                entry.getLedgerEntryId(),
                entry.getAccountId(),
                entry.getAuthorizationTransactionId(),
                entry.getHoldId(),
                entry.getEntryReference(),
                entry.getSourceType(),
                entry.getSourceId(),
                entry.getEntryType(),
                entry.getAmount(),
                entry.getCurrencyCode(),
                entry.getDescription(),
                entry.getCreatedAt());
    }
}
