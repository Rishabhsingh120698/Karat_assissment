package com.discover.authorization.controller;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.discover.authorization.dto.PaymentRefundRequest;
import com.discover.authorization.dto.PaymentRefundResponse;
import com.discover.authorization.service.PaymentRefundService;

@RestController
@RequestMapping("/api")
public class PaymentRefundController {
    private final PaymentRefundService refundService;
    public PaymentRefundController(PaymentRefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping("/authorizations/{authorizationTransactionId}/refunds")
    public ResponseEntity<PaymentRefundResponse> createRefund(
            @PathVariable Long authorizationTransactionId,
            @Valid @RequestBody PaymentRefundRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(refundService.createRefund(authorizationTransactionId, request));
    }

    @GetMapping("/refunds/{refundId}")
    public ResponseEntity<PaymentRefundResponse> getRefund(@PathVariable Long refundId) {
        return ResponseEntity.ok(refundService.getRefund(refundId));
    }

    @GetMapping("/authorizations/{authorizationTransactionId}/refunds")
    public ResponseEntity<List<PaymentRefundResponse>> getRefundsForAuthorization(
            @PathVariable Long authorizationTransactionId) {
        return ResponseEntity.ok(refundService.getRefundsForAuthorization(authorizationTransactionId));
    }
}
