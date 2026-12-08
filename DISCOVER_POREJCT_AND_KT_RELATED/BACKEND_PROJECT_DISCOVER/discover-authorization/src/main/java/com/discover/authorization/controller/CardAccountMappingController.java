
package com.discover.authorization.controller;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.discover.authorization.dto.AccountCardMappingRequest;
import com.discover.authorization.dto.CardAccountMappingResponse;
import com.discover.authorization.service.CardAccountMappingService;

@RestController
public class CardAccountMappingController {

    private final CardAccountMappingService mappingService;

    public CardAccountMappingController(
            CardAccountMappingService mappingService) {

        this.mappingService = mappingService;
    }

    // MAP CARD TO ACCOUNT
    @PutMapping("/api/cards/{cardId}/account")
    public ResponseEntity<CardAccountMappingResponse> mapCardToAccount(
            @PathVariable Long cardId,
            @Valid @RequestBody AccountCardMappingRequest request) {

        CardAccountMappingResponse response =
                mappingService.mapCardToAccount(
                        cardId, request.getAccountId());

        return ResponseEntity.ok(response);
    }

    // GET ALL CARDS MAPPED TO AN ACCOUNT
    @GetMapping("/api/accounts/{accountId}/cards")
    public ResponseEntity<List<CardAccountMappingResponse>>
            getCardsByAccountId(@PathVariable Long accountId) {

        return ResponseEntity.ok(
                mappingService.getCardsByAccountId(accountId));
    }

    // UNMAP CARD FROM ACCOUNT
    @DeleteMapping("/api/cards/{cardId}/account")
    public ResponseEntity<Void> unmapCardFromAccount(
            @PathVariable Long cardId) {

        mappingService.unmapCardFromAccount(cardId);

        return ResponseEntity.noContent().build();
    }
}
