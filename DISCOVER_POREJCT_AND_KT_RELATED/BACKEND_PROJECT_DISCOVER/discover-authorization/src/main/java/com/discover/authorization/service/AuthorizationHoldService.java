package com.discover.authorization.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.dto.AuthorizationHoldResponse;
import com.discover.authorization.dto.AvailableBalanceResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.AuthorizationHold;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.AuthorizationHoldRepository;

@Service
public class AuthorizationHoldService {

    private final AuthorizationHoldRepository holdRepository;
    private final AccountRepository accountRepository;
    private final LedgerService ledgerService;

    public AuthorizationHoldService(AuthorizationHoldRepository holdRepository,
            AccountRepository accountRepository, LedgerService ledgerService) {
        this.holdRepository = holdRepository;
        this.accountRepository = accountRepository;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public AuthorizationHoldResponse createHoldForApprovedAuthorization(
            AuthorizationTransaction transaction, Account lockedAccount) {

        if (transaction == null || !"APPROVED".equals(transaction.getAuthorizationStatus())) {
            throw new IllegalArgumentException("A hold can only be created for an approved authorization");
        }
        if (transaction.getAuthorizationTransactionId() == null || transaction.getAccountId() == null) {
            throw new IllegalArgumentException("Approved authorization must have an account and transaction ID");
        }
        if (!transaction.getAccountId().equals(lockedAccount.getAccountId())) {
            throw new IllegalArgumentException("Authorization account does not match locked account");
        }
        if (holdRepository.existsByAuthorizationTransactionId(
                transaction.getAuthorizationTransactionId())) {
            throw new IllegalArgumentException("A hold already exists for this authorization");
        }

        AuthorizationHold hold = new AuthorizationHold();
        hold.setAuthorizationTransactionId(transaction.getAuthorizationTransactionId());
        hold.setAccountId(lockedAccount.getAccountId());
        hold.setHoldAmount(transaction.getTransactionAmount());
        hold.setHoldStatus("ACTIVE");
        hold.setCreatedAt(LocalDateTime.now());
        hold.setExpiresAt(LocalDateTime.now().plusHours(24));
        return toResponse(holdRepository.save(hold));
    }

    @Transactional(readOnly = true)
    public AuthorizationHoldResponse getHold(Long holdId) {
        return toResponse(findHold(holdId));
    }

    @Transactional
    public List<AuthorizationHoldResponse> getHoldsForAccount(Long accountId) {
        Account account = lockAccount(accountId);
        expireOldHolds(accountId);
        return holdRepository.findByAccountIdOrderByCreatedAtDesc(account.getAccountId())
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public AvailableBalanceResponse getAvailableBalance(Long accountId) {
        Account account = lockAccount(accountId);
        expireOldHolds(accountId);
        BigDecimal activeHolds = activeHoldTotal(accountId);
        BigDecimal available = account.getBalance().subtract(activeHolds);
        if (available.signum() < 0) {
            throw new IllegalStateException("Active holds exceed the account ledger balance; account requires review");
        }
        return new AvailableBalanceResponse(account.getAccountId(), account.getAccountNumber(),
                account.getCurrencyCode(), account.getBalance(), activeHolds, available);
    }

    @Transactional
    public AuthorizationHoldResponse captureHold(Long holdId) {
        AuthorizationHold initialHold = findHold(holdId);
        Account account = lockAccount(initialHold.getAccountId());
        // Keep the global lock order consistent: account first, then hold.
        AuthorizationHold hold = holdRepository.findByIdForUpdate(holdId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Authorization hold not found: " + holdId));
        if (!account.getAccountId().equals(hold.getAccountId())) {
            throw new IllegalStateException("Hold account changed while capture was being processed");
        }

        expireIfNeeded(hold);
        if ("EXPIRED".equals(hold.getHoldStatus())) {
            holdRepository.save(hold);
            return toResponse(hold);
        }
        requireActive(hold, "capture");

        if (account.getBalance().compareTo(hold.getHoldAmount()) < 0) {
            throw new IllegalStateException(
                    "Ledger balance is lower than the hold amount; capture cannot proceed");
        }

        account.setBalance(account.getBalance().subtract(hold.getHoldAmount()));
        hold.setHoldStatus("CAPTURED");

        accountRepository.save(account);
        AuthorizationHold savedHold = holdRepository.save(hold);

        // Same transaction: if ledger insertion fails, balance and hold status roll back.
        ledgerService.recordCapture(savedHold, account);

        return toResponse(savedHold);
    }

    @Transactional
    public AuthorizationHoldResponse releaseHold(Long holdId) {
        AuthorizationHold initialHold = findHold(holdId);
        Account account = lockAccount(initialHold.getAccountId());
        // Keep the global lock order consistent: account first, then hold.
        AuthorizationHold hold = holdRepository.findByIdForUpdate(holdId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Authorization hold not found: " + holdId));
        if (!account.getAccountId().equals(hold.getAccountId())) {
            throw new IllegalStateException("Hold account changed while release was being processed");
        }

        expireIfNeeded(hold);
        if ("EXPIRED".equals(hold.getHoldStatus())) {
            holdRepository.save(hold);
            return toResponse(hold);
        }
        requireActive(hold, "release");
        hold.setHoldStatus("RELEASED");
        return toResponse(holdRepository.save(hold));
    }

    private Account lockAccount(Long accountId) {
        return accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + accountId));
    }

    private AuthorizationHold findHold(Long holdId) {
        return holdRepository.findById(holdId)
                .orElseThrow(() -> new IllegalArgumentException("Authorization hold not found: " + holdId));
    }

    private void expireOldHolds(Long accountId) {
        holdRepository.expireHoldsForAccount(accountId, LocalDateTime.now());
    }

    private void expireIfNeeded(AuthorizationHold hold) {
        if ("ACTIVE".equals(hold.getHoldStatus()) && hold.getExpiresAt() != null
                && !hold.getExpiresAt().isAfter(LocalDateTime.now())) {
            hold.setHoldStatus("EXPIRED");
        }
    }

    private BigDecimal activeHoldTotal(Long accountId) {
        BigDecimal total = holdRepository.getTotalActiveHolds(accountId, LocalDateTime.now());
        return total == null ? BigDecimal.ZERO : total;
    }

    private void requireActive(AuthorizationHold hold, String action) {
        if (!"ACTIVE".equals(hold.getHoldStatus())) {
            throw new IllegalArgumentException("Cannot " + action + " hold in status " + hold.getHoldStatus());
        }
    }

    private AuthorizationHoldResponse toResponse(AuthorizationHold hold) {
        return new AuthorizationHoldResponse(hold.getHoldId(),
                hold.getAuthorizationTransactionId(), hold.getAccountId(),
                hold.getHoldAmount(), hold.getHoldStatus(), hold.getCreatedAt(), hold.getExpiresAt());
    }
}
