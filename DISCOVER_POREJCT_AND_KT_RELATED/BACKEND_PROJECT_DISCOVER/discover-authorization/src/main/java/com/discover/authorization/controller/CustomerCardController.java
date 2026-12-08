
package com.discover.authorization.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.dto.CardResponse;
import com.discover.authorization.service.CardService;

@RestController
public class CustomerCardController {

    private final CardService cardService;

    public CustomerCardController(CardService cardService) {
        this.cardService = cardService;
    }

    // GET ALL CARDS BELONGING TO A CUSTOMER
    @GetMapping("/api/customers/{customerId}/cards")
    public ResponseEntity<List<CardResponse>> getCustomerCards(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                cardService.getCardsByCustomerId(customerId));
    }
}
