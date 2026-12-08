package com.discover.authorization.pos.receipt.controller;

import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.discover.authorization.pos.receipt.dto.PosReceiptResponse;
import com.discover.authorization.pos.receipt.service.PosReceiptService;

@RestController
@RequestMapping("/api/pos/transactions/{posPaymentId}/receipts")
public class PosReceiptController {
    private final PosReceiptService service;
    public PosReceiptController(PosReceiptService service) { this.service = service; }

    @GetMapping("/transaction")
    public ResponseEntity<PosReceiptResponse> transactionReceipt(@PathVariable Long posPaymentId, Principal principal) {
        return ResponseEntity.ok(service.transactionReceipt(principal.getName(), posPaymentId));
    }

    @GetMapping("/refunds/{refundId}")
    public ResponseEntity<PosReceiptResponse> refundReceipt(@PathVariable Long posPaymentId,
            @PathVariable Long refundId, Principal principal) {
        return ResponseEntity.ok(service.refundReceipt(principal.getName(), posPaymentId, refundId));
    }
}
