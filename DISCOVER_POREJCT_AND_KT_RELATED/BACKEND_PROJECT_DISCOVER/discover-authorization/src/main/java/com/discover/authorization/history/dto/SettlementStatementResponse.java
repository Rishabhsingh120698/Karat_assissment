package com.discover.authorization.history.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import com.discover.authorization.settlement.entity.SettlementRecord;

public class SettlementStatementResponse {
    private Long settlementBatchId;
    private String settlementReference;
    private Long clearingBatchId;
    private String merchantCode;
    private String currencyCode;
    private Integer recordCount;
    private BigDecimal grossAmount;
    private BigDecimal acquirerFeeAmount;
    private BigDecimal networkFeeAmount;
    private BigDecimal taxAmount;
    private BigDecimal netSettlementAmount;
    private String settlementStatus;
    private LocalDateTime createdAt;
    private LocalDateTime settledAt;
    private List<SettlementRecord> records;

    public SettlementStatementResponse(Long id, String reference, Long clearingBatchId, String merchantCode,
            String currencyCode, Integer count, BigDecimal gross, BigDecimal acquirerFee,
            BigDecimal networkFee, BigDecimal tax, BigDecimal net, String status,
            LocalDateTime createdAt, LocalDateTime settledAt, List<SettlementRecord> records) {
        this.settlementBatchId=id; this.settlementReference=reference; this.clearingBatchId=clearingBatchId;
        this.merchantCode=merchantCode; this.currencyCode=currencyCode; this.recordCount=count;
        this.grossAmount=gross; this.acquirerFeeAmount=acquirerFee; this.networkFeeAmount=networkFee;
        this.taxAmount=tax; this.netSettlementAmount=net; this.settlementStatus=status;
        this.createdAt=createdAt; this.settledAt=settledAt; this.records=records;
    }
    public Long getSettlementBatchId(){return settlementBatchId;}
    public String getSettlementReference(){return settlementReference;}
    public Long getClearingBatchId(){return clearingBatchId;}
    public String getMerchantCode(){return merchantCode;}
    public String getCurrencyCode(){return currencyCode;}
    public Integer getRecordCount(){return recordCount;}
    public BigDecimal getGrossAmount(){return grossAmount;}
    public BigDecimal getAcquirerFeeAmount(){return acquirerFeeAmount;}
    public BigDecimal getNetworkFeeAmount(){return networkFeeAmount;}
    public BigDecimal getTaxAmount(){return taxAmount;}
    public BigDecimal getNetSettlementAmount(){return netSettlementAmount;}
    public String getSettlementStatus(){return settlementStatus;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public LocalDateTime getSettledAt(){return settledAt;}
    public List<SettlementRecord> getRecords(){return records;}
}
