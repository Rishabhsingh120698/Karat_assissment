package com.discover.authorization.service;

import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.dto.PaymentReversalRequest;
import com.discover.authorization.dto.PaymentReversalResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.AuthorizationHold;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.PaymentReversal;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.AuthorizationHoldRepository;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.PaymentReversalRepository;

@Service
public class PaymentReversalService {
    private final AuthorizationRepository authorizationRepository;
    private final AuthorizationHoldRepository holdRepository;
    private final PaymentReversalRepository reversalRepository;
    private final AccountRepository accountRepository;

    public PaymentReversalService(AuthorizationRepository authorizationRepository,
            AuthorizationHoldRepository holdRepository,
            PaymentReversalRepository reversalRepository,
            AccountRepository accountRepository) {
        this.authorizationRepository = authorizationRepository;
        this.holdRepository = holdRepository;
        this.reversalRepository = reversalRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public PaymentReversalResponse reverseAuthorization(Long authorizationTransactionId,
            PaymentReversalRequest request) {
        if (authorizationTransactionId == null || authorizationTransactionId <= 0) {
            throw new IllegalArgumentException("Authorization transaction ID must be positive");
        }
        if (request == null || request.getReversalReference() == null
                || request.getReversalReason() == null) {
            throw new IllegalArgumentException("Reversal reference and reason are required");
        }

        String reference = request.getReversalReference().trim();
        String reason = request.getReversalReason().trim();
        if (reference.isEmpty() || reason.isEmpty()) {
            throw new IllegalArgumentException("Reversal reference and reason are required");
        }
        if (reversalRepository.existsByAuthorizationTransactionId(authorizationTransactionId)) {
            throw new IllegalArgumentException("This authorization has already been reversed");
        }
        if (reversalRepository.existsByReversalReference(reference)) {
            throw new IllegalArgumentException("Duplicate reversal reference: " + reference);
        }

        AuthorizationTransaction authorization = authorizationRepository.findById(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Authorization transaction not found: " + authorizationTransactionId));

        if (!"APPROVED".equals(authorization.getAuthorizationStatus())) {
            throw new IllegalArgumentException("Only approved authorizations can be reversed");
        }
        if (authorization.getAccountId() == null) {
            throw new IllegalArgumentException("Authorization has no linked account");
        }

        // Same account lock used by authorization, capture and release operations.
        Account account = accountRepository.findByIdForUpdate(authorization.getAccountId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Account not found: " + authorization.getAccountId()));

        AuthorizationHold hold = holdRepository.findByAuthorizationTransactionId(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No authorization hold exists for this authorization"));

        if (!account.getAccountId().equals(hold.getAccountId())) {
            throw new IllegalStateException("Hold account does not match authorization account");
        }
        if (!"ACTIVE".equals(hold.getHoldStatus())) {
            throw new IllegalArgumentException("Only ACTIVE holds can be reversed. Current hold status: "
                    + hold.getHoldStatus());
        }
        if (hold.getExpiresAt() != null && !hold.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Authorization hold has expired and cannot be reversed");
        }

        hold.setHoldStatus("RELEASED");
        holdRepository.save(hold);

        PaymentReversal reversal = new PaymentReversal();
        reversal.setAuthorizationTransactionId(authorizationTransactionId);
        reversal.setHoldId(hold.getHoldId());
        reversal.setAccountId(account.getAccountId());
        reversal.setReversalReference(reference);
        reversal.setReversalAmount(hold.getHoldAmount());
        reversal.setReversalReason(reason);
        reversal.setReversalStatus("COMPLETED");
        reversal.setCreatedAt(LocalDateTime.now());

        PaymentReversal saved = reversalRepository.save(reversal);
        return toResponse(saved, hold.getHoldStatus());
    }

    @Transactional(readOnly = true)
    public PaymentReversalResponse getReversal(Long reversalId) {
        PaymentReversal reversal = reversalRepository.findById(reversalId)
                .orElseThrow(() -> new IllegalArgumentException("Payment reversal not found: " + reversalId));
        String holdStatus = holdRepository.findById(reversal.getHoldId())
                .map(AuthorizationHold::getHoldStatus).orElse("UNKNOWN");
        return toResponse(reversal, holdStatus);
    }

    @Transactional(readOnly = true)
    public PaymentReversalResponse getReversalByAuthorization(Long authorizationTransactionId) {
        PaymentReversal reversal = reversalRepository.findByAuthorizationTransactionId(authorizationTransactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "No reversal found for authorization: " + authorizationTransactionId));
        String holdStatus = holdRepository.findById(reversal.getHoldId())
                .map(AuthorizationHold::getHoldStatus).orElse("UNKNOWN");
        return toResponse(reversal, holdStatus);
    }

    private PaymentReversalResponse toResponse(PaymentReversal r, String holdStatus) {
        return new PaymentReversalResponse(r.getReversalId(), r.getAuthorizationTransactionId(),
                r.getHoldId(), r.getAccountId(), r.getReversalReference(), r.getReversalAmount(),
                r.getReversalStatus(), r.getReversalReason(), holdStatus, r.getCreatedAt());
    }
}
