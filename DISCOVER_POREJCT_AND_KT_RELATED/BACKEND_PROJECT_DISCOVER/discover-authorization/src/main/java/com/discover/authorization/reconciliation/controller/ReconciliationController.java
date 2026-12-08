package com.discover.authorization.reconciliation.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.discover.authorization.reconciliation.dto.ReconciliationItemResponse;
import com.discover.authorization.reconciliation.dto.ReconciliationRunResponse;
import com.discover.authorization.reconciliation.service.ReconciliationService;

@RestController
@RequestMapping("/api/reconciliation")
public class ReconciliationController {
    private final ReconciliationService reconciliationService;
    public ReconciliationController(ReconciliationService reconciliationService){this.reconciliationService=reconciliationService;}
    @PostMapping("/runs")
    public ResponseEntity<ReconciliationRunResponse> reconcile(@RequestParam Long settlementBatchId){
        return ResponseEntity.status(HttpStatus.CREATED).body(reconciliationService.reconcileSettlementBatch(settlementBatchId));
    }
    @GetMapping("/runs")
    public ResponseEntity<List<ReconciliationRunResponse>> getRuns(){return ResponseEntity.ok(reconciliationService.getRuns());}
    @GetMapping("/runs/{runId}")
    public ResponseEntity<ReconciliationRunResponse> getRun(@PathVariable Long runId){return ResponseEntity.ok(reconciliationService.getRun(runId));}
    @GetMapping("/runs/{runId}/items")
    public ResponseEntity<List<ReconciliationItemResponse>> getItems(@PathVariable Long runId){return ResponseEntity.ok(reconciliationService.getItems(runId));}
}
