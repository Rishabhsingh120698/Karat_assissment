package com.discover.authorization.history.controller;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;

import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.history.dto.AccountStatementResponse;
import com.discover.authorization.history.dto.SettlementStatementResponse;
import com.discover.authorization.history.dto.TransactionHistoryResponse;
import com.discover.authorization.history.service.TransactionHistoryService;

@RestController
@RequestMapping("/api/history")
public class TransactionHistoryController {
    private final TransactionHistoryService service;
    public TransactionHistoryController(TransactionHistoryService service) { this.service = service; }

    @GetMapping("/customers/{customerId}/transactions")
    public ResponseEntity<Page<TransactionHistoryResponse>> customerHistory(
            @PathVariable Long customerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(service.customerHistory(customerId, fromDate, toDate, page, size));
    }

    @GetMapping("/merchants/{merchantCode}/transactions")
    public ResponseEntity<Page<TransactionHistoryResponse>> merchantHistory(
            @PathVariable String merchantCode,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(service.merchantHistory(merchantCode, fromDate, toDate, page, size));
    }

    @GetMapping("/accounts/{accountId}/statement")
    public ResponseEntity<Page<AccountStatementResponse>> accountStatement(
            @PathVariable Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(service.accountStatement(accountId, fromDate, toDate, page, size));
    }

    @GetMapping("/settlements/{settlementBatchId}/statement")
    public ResponseEntity<SettlementStatementResponse> settlementStatement(@PathVariable Long settlementBatchId) {
        return ResponseEntity.ok(service.settlementStatement(settlementBatchId));
    }

    @GetMapping(value = "/accounts/{accountId}/statement.csv", produces = "text/csv")
    public ResponseEntity<InputStreamResource> exportAccountStatement(
            @PathVariable Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate) {
        ByteArrayInputStream csv = service.exportAccountStatementCsv(accountId, fromDate, toDate);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=account-" + accountId + "-statement.csv")
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(new InputStreamResource(csv));
    }
}
