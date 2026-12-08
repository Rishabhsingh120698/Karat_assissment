package com.discover.authorization.pos.controller;

import java.security.Principal;
import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.dto.PaymentRefundRequest;
import com.discover.authorization.dto.PaymentRefundResponse;
import com.discover.authorization.pos.dto.PosRefundEligibilityResponse;
import com.discover.authorization.pos.service.PosRefundService;

@RestController
@RequestMapping("/api/pos/transactions/{posPaymentId}/refunds")
public class PosRefundController {
    private final PosRefundService service;
    public PosRefundController(PosRefundService service) { this.service = service; }

    @GetMapping("/eligibility")
    public ResponseEntity<PosRefundEligibilityResponse> eligibility(@PathVariable Long posPaymentId, Principal principal) {
        return ResponseEntity.ok(service.checkEligibility(principal.getName(), posPaymentId));
    }

    @PostMapping
    public ResponseEntity<PaymentRefundResponse> create(@PathVariable Long posPaymentId,
            @Valid @RequestBody PaymentRefundRequest request, Principal principal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.createRefund(principal.getName(), posPaymentId, request));
    }

    @GetMapping
    public ResponseEntity<List<PaymentRefundResponse>> history(@PathVariable Long posPaymentId, Principal principal) {
        return ResponseEntity.ok(service.getRefunds(principal.getName(), posPaymentId));
    }
}
