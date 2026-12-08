package com.discover.authorization.reconciliation.dto;
import java.math.BigDecimal; import java.time.LocalDateTime;
public class ReconciliationItemResponse {
    private Long reconciliationItemId; private Long settlementRecordId; private Long clearingRecordId; private String checkType; private String resultStatus; private String description; private BigDecimal expectedAmount; private BigDecimal actualAmount; private String currencyCode; private LocalDateTime createdAt;
    public Long getReconciliationItemId(){return reconciliationItemId;} public void setReconciliationItemId(Long v){reconciliationItemId=v;}
    public Long getSettlementRecordId(){return settlementRecordId;} public void setSettlementRecordId(Long v){settlementRecordId=v;}
    public Long getClearingRecordId(){return clearingRecordId;} public void setClearingRecordId(Long v){clearingRecordId=v;}
    public String getCheckType(){return checkType;} public void setCheckType(String v){checkType=v;}
    public String getResultStatus(){return resultStatus;} public void setResultStatus(String v){resultStatus=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public BigDecimal getExpectedAmount(){return expectedAmount;} public void setExpectedAmount(BigDecimal v){expectedAmount=v;}
    public BigDecimal getActualAmount(){return actualAmount;} public void setActualAmount(BigDecimal v){actualAmount=v;}
    public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
