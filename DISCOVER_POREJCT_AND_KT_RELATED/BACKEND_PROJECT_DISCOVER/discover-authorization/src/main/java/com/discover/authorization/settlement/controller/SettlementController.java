package com.discover.authorization.settlement.controller;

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

import com.discover.authorization.settlement.dto.SettlementBatchRequest;
import com.discover.authorization.settlement.dto.SettlementBatchResponse;
import com.discover.authorization.settlement.dto.SettlementEligibilityResponse;
import com.discover.authorization.settlement.dto.SettlementFeeProfileRequest;
import com.discover.authorization.settlement.dto.SettlementFeeProfileResponse;
import com.discover.authorization.settlement.dto.SettlementRecordResponse;
import com.discover.authorization.settlement.service.SettlementService;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementService settlementService;

    public SettlementController(SettlementService settlementService) {
        this.settlementService = settlementService;
    }

    @PostMapping("/fee-profiles")
    public ResponseEntity<SettlementFeeProfileResponse> createFeeProfile(
            @Valid @RequestBody SettlementFeeProfileRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(settlementService.createFeeProfile(request));
    }

    @GetMapping("/fee-profiles")
    public ResponseEntity<List<SettlementFeeProfileResponse>> getFeeProfiles() {
        return ResponseEntity.ok(settlementService.getFeeProfiles());
    }

    @GetMapping("/fee-profiles/{merchantCode}")
    public ResponseEntity<SettlementFeeProfileResponse> getFeeProfile(@PathVariable String merchantCode) {
        return ResponseEntity.ok(settlementService.getFeeProfile(merchantCode));
    }

    @GetMapping("/eligible")
    public ResponseEntity<SettlementEligibilityResponse> getEligibility(
            @RequestParam Long clearingBatchId, @RequestParam String merchantCode) {
        return ResponseEntity.ok(settlementService.getEligibility(clearingBatchId, merchantCode));
    }

    @PostMapping("/batches")
    public ResponseEntity<SettlementBatchResponse> generateSettlement(
            @Valid @RequestBody SettlementBatchRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(settlementService.generateSettlement(request));
    }

    @PostMapping("/batches/{settlementBatchId}/complete")
    public ResponseEntity<SettlementBatchResponse> completeSettlement(@PathVariable Long settlementBatchId) {
        return ResponseEntity.ok(settlementService.completeSettlement(settlementBatchId));
    }

    @GetMapping("/batches")
    public ResponseEntity<List<SettlementBatchResponse>> getAllSettlements() {
        return ResponseEntity.ok(settlementService.getAllSettlements());
    }

    @GetMapping("/batches/{settlementBatchId}")
    public ResponseEntity<SettlementBatchResponse> getSettlement(@PathVariable Long settlementBatchId) {
        return ResponseEntity.ok(settlementService.getSettlement(settlementBatchId));
    }

    @GetMapping("/batches/{settlementBatchId}/records")
    public ResponseEntity<List<SettlementRecordResponse>> getSettlementRecords(
            @PathVariable Long settlementBatchId) {
        return ResponseEntity.ok(settlementService.getSettlementRecords(settlementBatchId));
    }

    @GetMapping("/records/{settlementRecordId}")
    public ResponseEntity<SettlementRecordResponse> getSettlementRecord(@PathVariable Long settlementRecordId) {
        return ResponseEntity.ok(settlementService.getSettlementRecord(settlementRecordId));
    }
}
