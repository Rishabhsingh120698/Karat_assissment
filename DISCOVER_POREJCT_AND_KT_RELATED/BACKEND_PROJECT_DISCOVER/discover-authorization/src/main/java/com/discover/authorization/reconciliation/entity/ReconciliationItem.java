package com.discover.authorization.reconciliation.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "reconciliation_items", indexes = {
    @Index(name = "idx_recon_item_run", columnList = "reconciliation_run_id"),
    @Index(name = "idx_recon_item_result", columnList = "result_status")})
public class ReconciliationItem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reconciliation_item_id")
    private Long reconciliationItemId;
    @Column(name = "reconciliation_run_id", nullable = false)
    private Long reconciliationRunId;
    @Column(name = "settlement_record_id")
    private Long settlementRecordId;
    @Column(name = "clearing_record_id")
    private Long clearingRecordId;
    @Column(name = "check_type", nullable = false, length = 50)
    private String checkType;
    @Column(name = "result_status", nullable = false, length = 20)
    private String resultStatus;
    @Column(name = "description", nullable = false, length = 500)
    private String description;
    @Column(name = "expected_amount", precision = 19, scale = 2)
    private BigDecimal expectedAmount;
    @Column(name = "actual_amount", precision = 19, scale = 2)
    private BigDecimal actualAmount;
    @Column(name = "currency_code", length = 3)
    private String currencyCode;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    public ReconciliationItem() { }
    @PrePersist public void beforeInsert(){if(createdAt==null)createdAt=LocalDateTime.now();}
    public Long getReconciliationItemId(){return reconciliationItemId;}
    public Long getReconciliationRunId(){return reconciliationRunId;} public void setReconciliationRunId(Long v){reconciliationRunId=v;}
    public Long getSettlementRecordId(){return settlementRecordId;} public void setSettlementRecordId(Long v){settlementRecordId=v;}
    public Long getClearingRecordId(){return clearingRecordId;} public void setClearingRecordId(Long v){clearingRecordId=v;}
    public String getCheckType(){return checkType;} public void setCheckType(String v){checkType=v;}
    public String getResultStatus(){return resultStatus;} public void setResultStatus(String v){resultStatus=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public BigDecimal getExpectedAmount(){return expectedAmount;} public void setExpectedAmount(BigDecimal v){expectedAmount=v;}
    public BigDecimal getActualAmount(){return actualAmount;} public void setActualAmount(BigDecimal v){actualAmount=v;}
    public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
