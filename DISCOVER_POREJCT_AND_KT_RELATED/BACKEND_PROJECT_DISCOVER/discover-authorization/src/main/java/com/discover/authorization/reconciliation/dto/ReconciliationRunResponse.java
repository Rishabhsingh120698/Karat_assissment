package com.discover.authorization.reconciliation.dto;
import java.time.LocalDateTime;
public class ReconciliationRunResponse {
    private Long reconciliationRunId; private String runReference; private Long settlementBatchId; private String runStatus; private Integer totalChecks; private Integer matchedChecks; private Integer exceptionChecks; private LocalDateTime createdAt; private LocalDateTime completedAt;
    public Long getReconciliationRunId(){return reconciliationRunId;} public void setReconciliationRunId(Long v){reconciliationRunId=v;}
    public String getRunReference(){return runReference;} public void setRunReference(String v){runReference=v;}
    public Long getSettlementBatchId(){return settlementBatchId;} public void setSettlementBatchId(Long v){settlementBatchId=v;}
    public String getRunStatus(){return runStatus;} public void setRunStatus(String v){runStatus=v;}
    public Integer getTotalChecks(){return totalChecks;} public void setTotalChecks(Integer v){totalChecks=v;}
    public Integer getMatchedChecks(){return matchedChecks;} public void setMatchedChecks(Integer v){matchedChecks=v;}
    public Integer getExceptionChecks(){return exceptionChecks;} public void setExceptionChecks(Integer v){exceptionChecks=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public LocalDateTime getCompletedAt(){return completedAt;} public void setCompletedAt(LocalDateTime v){completedAt=v;}
}
