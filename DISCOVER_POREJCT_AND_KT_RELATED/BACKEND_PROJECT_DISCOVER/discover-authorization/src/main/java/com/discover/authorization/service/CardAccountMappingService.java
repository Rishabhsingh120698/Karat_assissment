
package com.discover.authorization.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.dto.CardAccountMappingResponse;
import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.Card;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.CardRepository;

@Service
@Transactional
public class CardAccountMappingService {

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;

    public CardAccountMappingService(
            CardRepository cardRepository,
            AccountRepository accountRepository) {

        this.cardRepository = cardRepository;
        this.accountRepository = accountRepository;
    }

    // MAP CARD TO ACCOUNT
    public CardAccountMappingResponse mapCardToAccount(
            Long cardId, Long accountId) {

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Card not found: " + cardId));

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Account not found: " + accountId));

        Long cardCustomerId =
                card.getCustomer().getCustomerId();

        Long accountCustomerId =
                account.getCustomer().getCustomerId();

        if (!cardCustomerId.equals(accountCustomerId)) {
            throw new IllegalArgumentException(
                "Card and account must belong to the same customer");
        }

        if ("CLOSED".equals(account.getAccountStatus())) {
            throw new IllegalArgumentException(
                "Cannot map a card to a closed account");
        }

        if (card.getAccount() != null
                && !card.getAccount().getAccountId().equals(accountId)) {
            throw new IllegalArgumentException(
                "Card is already mapped to another account");
        }

        card.setAccount(account);

        Card savedCard = cardRepository.save(card);

        return convertToResponse(savedCard);
    }

    // GET CARDS MAPPED TO AN ACCOUNT
    @Transactional(readOnly = true)
    public List<CardAccountMappingResponse> getCardsByAccountId(
            Long accountId) {

        if (!accountRepository.existsById(accountId)) {
            throw new IllegalArgumentException(
                    "Account not found: " + accountId);
        }

        return cardRepository.findByAccount_AccountId(accountId)
                .stream()
                .map(this::convertToResponse)
                .toList();
    }

    // REMOVE CARD-ACCOUNT MAPPING
    public void unmapCardFromAccount(Long cardId) {

        Card card = cardRepository.findById(cardId)
                .orElseThrow(() ->
                    new IllegalArgumentException(
                        "Card not found: " + cardId));

        if (card.getAccount() == null) {
            throw new IllegalArgumentException(
                    "Card is not mapped to an account");
        }

        card.setAccount(null);

        cardRepository.save(card);
    }

    // ENTITY TO RESPONSE DTO
    private CardAccountMappingResponse convertToResponse(
            Card card) {

        Account account = card.getAccount();

        return new CardAccountMappingResponse(
                card.getCardId(),
                card.getCustomer().getCustomerId(),
                account == null ? null : account.getAccountId(),
                account == null ? null : account.getAccountNumber(),
                card.getMaskedCardNumber(),
                card.getCardType(),
                card.getCardStatus()
        );
    }
}
