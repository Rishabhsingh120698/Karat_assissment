package com.discover.authorization.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.dto.AuthorizationRequest;
import com.discover.authorization.dto.AuthorizationResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.Card;
import com.discover.authorization.mapper.AuthorizationMapper;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.AuthorizationHoldRepository;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.CardRepository;

@Service
public class AuthorizationService {

    private final AuthorizationRepository authorizationRepository;
    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final AuthorizationHoldRepository holdRepository;
    private final AuthorizationValidator authorizationValidator;
    private final AuthorizationMapper authorizationMapper;
    private final AuthorizationHoldService holdService;

    public AuthorizationService(AuthorizationRepository authorizationRepository,
            CardRepository cardRepository, AccountRepository accountRepository,
            AuthorizationHoldRepository holdRepository,
            AuthorizationValidator authorizationValidator,
            AuthorizationMapper authorizationMapper,
            AuthorizationHoldService holdService) {
        this.authorizationRepository = authorizationRepository;
        this.cardRepository = cardRepository;
        this.accountRepository = accountRepository;
        this.holdRepository = holdRepository;
        this.authorizationValidator = authorizationValidator;
        this.authorizationMapper = authorizationMapper;
        this.holdService = holdService;
    }

    @Transactional
    public AuthorizationResponse authorize(AuthorizationRequest request) {
        if (authorizationRepository.existsByTransactionReference(request.getTransactionReference())) {
            throw new IllegalArgumentException("Duplicate transaction reference: "
                    + request.getTransactionReference());
        }

        Card card = cardRepository.findByCardToken(request.getCardToken()).orElse(null);
        if (card == null) {
            return saveDecision(request, null, null, "DECLINED", "14",
                    "Invalid card number or token");
        }

        AuthorizationValidator.Decision cardDecision = authorizationValidator.validateCard(card);
        if ("DECLINED".equals(cardDecision.getStatus())) {
            return saveDecision(request, card, null, cardDecision.getStatus(),
                    cardDecision.getResponseCode(), cardDecision.getMessage());
        }

        Account mappedAccount = card.getAccount();
        if (mappedAccount == null) {
            return saveDecision(request, card, null, "DECLINED", "57",
                    "Card is not mapped to an account");
        }

        // Lock the account row before checking active holds and available balance.
        Account account = accountRepository.findByIdForUpdate(mappedAccount.getAccountId())
                .orElse(null);
        if (account == null) {
            return saveDecision(request, card, null, "DECLINED", "57",
                    "Linked account was not found");
        }

        AuthorizationValidator.Decision accountDecision = authorizationValidator.validateAccount(account);
        if ("DECLINED".equals(accountDecision.getStatus())) {
            return saveDecision(request, card, account, accountDecision.getStatus(),
                    accountDecision.getResponseCode(), accountDecision.getMessage());
        }

        AuthorizationValidator.Decision currencyDecision =
                authorizationValidator.validateCurrency(account, request.getCurrencyCode());
        if ("DECLINED".equals(currencyDecision.getStatus())) {
            return saveDecision(request, card, account, currencyDecision.getStatus(),
                    currencyDecision.getResponseCode(), currencyDecision.getMessage());
        }

        holdRepository.expireHoldsForAccount(account.getAccountId(), LocalDateTime.now());
        BigDecimal activeHolds = holdRepository.getTotalActiveHolds(
                account.getAccountId(), LocalDateTime.now());
        if (activeHolds == null) activeHolds = BigDecimal.ZERO;
        BigDecimal availableBalance = account.getBalance().subtract(activeHolds);

        if (availableBalance.compareTo(request.getTransactionAmount()) < 0) {
            return saveDecision(request, card, account, "DECLINED", "51",
                    "Insufficient available funds");
        }

        AuthorizationResponse response = saveDecision(request, card, account,
                "APPROVED", "00", "Approved");

        AuthorizationTransaction savedTransaction = authorizationRepository
                .findByTransactionReference(request.getTransactionReference())
                .orElseThrow(() -> new IllegalStateException("Saved authorization could not be reloaded"));
        holdService.createHoldForApprovedAuthorization(savedTransaction, account);
        return response;
    }

    private AuthorizationResponse saveDecision(AuthorizationRequest request, Card card,
            Account account, String status, String responseCode, String message) {
        AuthorizationTransaction transaction = new AuthorizationTransaction();
        transaction.setTransactionReference(request.getTransactionReference());
        transaction.setCardId(card == null ? null : card.getCardId());
        transaction.setAccountId(account == null ? null : account.getAccountId());
        transaction.setTransactionAmount(request.getTransactionAmount());
        transaction.setCurrencyCode(request.getCurrencyCode());
        transaction.setMerchantId(request.getMerchantId());
        transaction.setMerchantCategoryCode(request.getMerchantCategoryCode());
        transaction.setTransactionType(request.getTransactionType());
        transaction.setAuthorizationStatus(status);
        transaction.setResponseCode(responseCode);
        transaction.setResponseMessage(message);
        if ("APPROVED".equals(status)) {
            transaction.setAuthorizationId("AUTH-" + UUID.randomUUID()
                    .toString().substring(0, 12).toUpperCase());
        }
        transaction.setProcessedAt(LocalDateTime.now());
        AuthorizationTransaction saved = authorizationRepository.save(transaction);
        return authorizationMapper.toResponse(saved);
    }
}
