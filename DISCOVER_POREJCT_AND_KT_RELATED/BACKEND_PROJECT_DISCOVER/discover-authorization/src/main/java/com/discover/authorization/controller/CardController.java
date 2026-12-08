
package com.discover.authorization.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.discover.authorization.dto.CardRequest;
import com.discover.authorization.dto.CardResponse;
import com.discover.authorization.service.CardService;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    // CREATE CARD
    @PostMapping
    public ResponseEntity<CardResponse> createCard(
            @Valid @RequestBody CardRequest request) {

        CardResponse response = cardService.createCard(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    // GET ALL CARDS
    @GetMapping
    public ResponseEntity<List<CardResponse>> getAllCards() {

        return ResponseEntity.ok(cardService.getAllCards());
    }

    // GET CARD BY ID
    @GetMapping("/{cardId}")
    public ResponseEntity<CardResponse> getCardById(
            @PathVariable Long cardId) {

        return cardService.getCardById(cardId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // UPDATE CARD
    @PutMapping("/{cardId}")
    public ResponseEntity<CardResponse> updateCard(
            @PathVariable Long cardId,
            @Valid @RequestBody CardRequest request) {

        return cardService.updateCard(cardId, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE CARD
    @DeleteMapping("/{cardId}")
    public ResponseEntity<Void> deleteCard(
            @PathVariable Long cardId) {

        boolean deleted = cardService.deleteCard(cardId);

        if (deleted) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }
}
