package com.discover.authorization.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.discover.authorization.dto.PaymentReversalRequest;
import com.discover.authorization.dto.PaymentReversalResponse;
import com.discover.authorization.service.PaymentReversalService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class PaymentReversalController {
    private final PaymentReversalService reversalService;

    public PaymentReversalController(PaymentReversalService reversalService) {
        this.reversalService = reversalService;
    }

    @PostMapping("/authorizations/{authorizationTransactionId}/reversals")
    public ResponseEntity<PaymentReversalResponse> reverseAuthorization(
            @PathVariable Long authorizationTransactionId,
            @Valid @RequestBody PaymentReversalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reversalService.reverseAuthorization(authorizationTransactionId, request));
    }

    @GetMapping("/payment-reversals/{reversalId}")
    public ResponseEntity<PaymentReversalResponse> getReversal(@PathVariable Long reversalId) {
        return ResponseEntity.ok(reversalService.getReversal(reversalId));
    }

    @GetMapping("/authorizations/{authorizationTransactionId}/reversals")
    public ResponseEntity<PaymentReversalResponse> getByAuthorization(
            @PathVariable Long authorizationTransactionId) {
        return ResponseEntity.ok(reversalService.getReversalByAuthorization(authorizationTransactionId));
    }
}
