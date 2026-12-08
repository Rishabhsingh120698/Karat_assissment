package com.discover.authorization.clearing.controller;

import java.util.List;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.clearing.dto.ClearingBatchRequest;
import com.discover.authorization.clearing.dto.ClearingBatchResponse;
import com.discover.authorization.clearing.dto.ClearingEligibilityResponse;
import com.discover.authorization.clearing.dto.ClearingRecordResponse;
import com.discover.authorization.clearing.service.ClearingService;

@RestController
@RequestMapping("/api/clearing")
public class ClearingController {

    private final ClearingService clearingService;

    public ClearingController(ClearingService clearingService) {
        this.clearingService = clearingService;
    }

    @GetMapping("/eligible")
    public ResponseEntity<ClearingEligibilityResponse> getEligibility(
            @RequestParam String currencyCode) {
        return ResponseEntity.ok(clearingService.getEligibility(currencyCode));
    }

    @PostMapping("/batches")
    public ResponseEntity<ClearingBatchResponse> generateBatch(
            @Valid @RequestBody ClearingBatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clearingService.generateBatch(request));
    }

    @GetMapping("/batches")
    public ResponseEntity<List<ClearingBatchResponse>> getAllBatches() {
        return ResponseEntity.ok(clearingService.getAllBatches());
    }

    @GetMapping("/batches/{batchId}")
    public ResponseEntity<ClearingBatchResponse> getBatch(@PathVariable Long batchId) {
        return ResponseEntity.ok(clearingService.getBatch(batchId));
    }

    @GetMapping("/batches/{batchId}/records")
    public ResponseEntity<List<ClearingRecordResponse>> getRecordsForBatch(
            @PathVariable Long batchId) {
        return ResponseEntity.ok(clearingService.getRecordsForBatch(batchId));
    }

    @GetMapping("/records/{recordId}")
    public ResponseEntity<ClearingRecordResponse> getRecord(@PathVariable Long recordId) {
        return ResponseEntity.ok(clearingService.getRecord(recordId));
    }
}
