
package com.discover.authorization.service;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.dto.CardRequest;
import com.discover.authorization.dto.CardResponse;
import com.discover.authorization.entity.Card;
import com.discover.authorization.entity.Customer;
import com.discover.authorization.repository.CardRepository;
import com.discover.authorization.repository.CustomerRepository;

@Service
public class CardService {

    private final CardRepository cardRepository;
    private final CustomerRepository customerRepository;

    public CardService(CardRepository cardRepository,
                       CustomerRepository customerRepository) {
        this.cardRepository = cardRepository;
        this.customerRepository = customerRepository;
    }

    // CREATE CARD
    @Transactional
    public CardResponse createCard(CardRequest request) {

        Customer customer = findCustomer(request.getCustomerId());

        validateExpiry(request);

        if (cardRepository.existsByCardToken(request.getCardToken())) {
            throw new IllegalArgumentException(
                    "Card token already exists");
        }

        Card card = new Card(
                request.getCardToken(),
                request.getMaskedCardNumber(),
                request.getCardType(),
                request.getCardStatus(),
                request.getExpiryMonth(),
                request.getExpiryYear(),
                customer
        );

        return convertToResponse(cardRepository.save(card));
    }

    // GET ALL CARDS
    @Transactional(readOnly = true)
    public List<CardResponse> getAllCards() {

        return cardRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // GET CARD BY ID
    @Transactional(readOnly = true)
    public Optional<CardResponse> getCardById(Long cardId) {

        return cardRepository.findById(cardId)
                .map(this::convertToResponse);
    }

    // GET ALL CARDS BY CUSTOMER ID
    @Transactional(readOnly = true)
    public List<CardResponse> getCardsByCustomerId(Long customerId) {

        if (!customerRepository.existsById(customerId)) {
            throw new IllegalArgumentException(
                    "Customer not found: " + customerId);
        }

        return cardRepository.findByCustomer_CustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    // UPDATE CARD
    @Transactional
    public Optional<CardResponse> updateCard(
            Long cardId, CardRequest request) {

        Optional<Card> optionalCard = cardRepository.findById(cardId);

        if (optionalCard.isEmpty()) {
            return Optional.empty();
        }

        Customer customer = findCustomer(request.getCustomerId());

        validateExpiry(request);

        if (cardRepository.existsByCardTokenAndCardIdNot(
                request.getCardToken(), cardId)) {

            throw new IllegalArgumentException(
                    "Card token already belongs to another card");
        }

        Card existingCard = optionalCard.get();

        existingCard.setCustomer(customer);
        existingCard.setCardToken(request.getCardToken());
        existingCard.setMaskedCardNumber(request.getMaskedCardNumber());
        existingCard.setCardType(request.getCardType());
        existingCard.setCardStatus(request.getCardStatus());
        existingCard.setExpiryMonth(request.getExpiryMonth());
        existingCard.setExpiryYear(request.getExpiryYear());

        Card updatedCard = cardRepository.save(existingCard);

        return Optional.of(convertToResponse(updatedCard));
    }

    // DELETE CARD
    @Transactional
    public boolean deleteCard(Long cardId) {

        if (!cardRepository.existsById(cardId)) {
            return false;
        }

        cardRepository.deleteById(cardId);
        return true;
    }

    // FIND CUSTOMER
    private Customer findCustomer(Long customerId) {

        return customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Customer not found: " + customerId));
    }

    // VALIDATE CARD EXPIRY
    private void validateExpiry(CardRequest request) {

        YearMonth expiryDate = YearMonth.of(
                request.getExpiryYear(),
                request.getExpiryMonth()
        );

        if (expiryDate.isBefore(YearMonth.now())) {
            throw new IllegalArgumentException(
                    "Card has already expired");
        }
    }

    // ENTITY TO RESPONSE DTO
    private CardResponse convertToResponse(Card card) {

        return new CardResponse(
                card.getCardId(),
                card.getCustomer().getCustomerId(),
                card.getCardToken(),
                card.getMaskedCardNumber(),
                card.getCardType(),
                card.getCardStatus(),
                card.getExpiryMonth(),
                card.getExpiryYear()
        );
    }
}
