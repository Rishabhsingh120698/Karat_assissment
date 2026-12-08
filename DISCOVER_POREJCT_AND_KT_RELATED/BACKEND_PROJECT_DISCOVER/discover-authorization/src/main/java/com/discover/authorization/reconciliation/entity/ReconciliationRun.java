package com.discover.authorization.reconciliation.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "reconciliation_runs", uniqueConstraints =
    @UniqueConstraint(name = "uk_reconciliation_run_reference", columnNames = "run_reference"),
    indexes = @Index(name = "idx_reconciliation_batch_created", columnList = "settlement_batch_id, created_at"))
public class ReconciliationRun {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reconciliation_run_id")
    private Long reconciliationRunId;
    @Column(name = "run_reference", nullable = false, length = 100)
    private String runReference;
    @Column(name = "settlement_batch_id", nullable = false)
    private Long settlementBatchId;
    @Column(name = "run_status", nullable = false, length = 20)
    private String runStatus;
    @Column(name = "total_checks", nullable = false)
    private Integer totalChecks;
    @Column(name = "matched_checks", nullable = false)
    private Integer matchedChecks;
    @Column(name = "exception_checks", nullable = false)
    private Integer exceptionChecks;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    public ReconciliationRun() { }
    @PrePersist public void beforeInsert() { if (createdAt == null) createdAt=LocalDateTime.now(); if(runStatus==null)runStatus="RUNNING"; if(totalChecks==null)totalChecks=0; if(matchedChecks==null)matchedChecks=0; if(exceptionChecks==null)exceptionChecks=0; }
    public Long getReconciliationRunId(){return reconciliationRunId;}
    public String getRunReference(){return runReference;} public void setRunReference(String v){runReference=v;}
    public Long getSettlementBatchId(){return settlementBatchId;} public void setSettlementBatchId(Long v){settlementBatchId=v;}
    public String getRunStatus(){return runStatus;} public void setRunStatus(String v){runStatus=v;}
    public Integer getTotalChecks(){return totalChecks;} public void setTotalChecks(Integer v){totalChecks=v;}
    public Integer getMatchedChecks(){return matchedChecks;} public void setMatchedChecks(Integer v){matchedChecks=v;}
    public Integer getExceptionChecks(){return exceptionChecks;} public void setExceptionChecks(Integer v){exceptionChecks=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getCompletedAt(){return completedAt;} public void setCompletedAt(LocalDateTime v){completedAt=v;}
}
