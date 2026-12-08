package com.discover.authorization.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.dto.LedgerEntryResponse;
import com.discover.authorization.dto.LedgerSummaryResponse;
import com.discover.authorization.service.LedgerService;

@RestController
@RequestMapping("/api")
public class LedgerController {

    private final LedgerService ledgerService;

    public LedgerController(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    @GetMapping("/accounts/{accountId}/ledger")
    public ResponseEntity<List<LedgerEntryResponse>> getAccountLedger(
            @PathVariable Long accountId) {
        return ResponseEntity.ok(ledgerService.getAccountLedger(accountId));
    }

    @GetMapping("/ledger/{ledgerEntryId}")
    public ResponseEntity<LedgerEntryResponse> getLedgerEntry(
            @PathVariable Long ledgerEntryId) {
        return ResponseEntity.ok(ledgerService.getLedgerEntry(ledgerEntryId));
    }

    @GetMapping("/accounts/{accountId}/ledger/summary")
    public ResponseEntity<LedgerSummaryResponse> getAccountLedgerSummary(
            @PathVariable Long accountId) {
        return ResponseEntity.ok(ledgerService.getAccountLedgerSummary(accountId));
    }
}
