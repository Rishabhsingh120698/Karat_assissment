package com.discover.authorization.settlement.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "settlement_batches",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_settlement_reference", columnNames = "settlement_reference"),
            @UniqueConstraint(name = "uk_settlement_clearing_merchant", columnNames = {"clearing_batch_id", "merchant_code"})
        },
        indexes = @Index(name = "idx_settlement_status_created", columnList = "settlement_status, created_at"))
public class SettlementBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "settlement_batch_id")
    private Long settlementBatchId;

    @Column(name = "settlement_reference", nullable = false, length = 100)
    private String settlementReference;

    @Column(name = "clearing_batch_id", nullable = false)
    private Long clearingBatchId;

    @Column(name = "merchant_code", nullable = false, length = 40)
    private String merchantCode;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "record_count", nullable = false)
    private Integer recordCount;

    @Column(name = "gross_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "acquirer_fee_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal acquirerFeeAmount;

    @Column(name = "network_fee_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal networkFeeAmount;

    @Column(name = "tax_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "net_settlement_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal netSettlementAmount;

    @Column(name = "settlement_status", nullable = false, length = 20)
    private String settlementStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "settled_at")
    private LocalDateTime settledAt;

    public SettlementBatch() { }

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (settlementStatus == null) settlementStatus = "PENDING";
        if (recordCount == null) recordCount = 0;
        if (grossAmount == null) grossAmount = BigDecimal.ZERO;
        if (acquirerFeeAmount == null) acquirerFeeAmount = BigDecimal.ZERO;
        if (networkFeeAmount == null) networkFeeAmount = BigDecimal.ZERO;
        if (taxAmount == null) taxAmount = BigDecimal.ZERO;
        if (netSettlementAmount == null) netSettlementAmount = BigDecimal.ZERO;
    }

    public Long getSettlementBatchId() { return settlementBatchId; }
    public String getSettlementReference() { return settlementReference; }
    public void setSettlementReference(String v) { settlementReference = v; }
    public Long getClearingBatchId() { return clearingBatchId; }
    public void setClearingBatchId(Long v) { clearingBatchId = v; }
    public String getMerchantCode() { return merchantCode; }
    public void setMerchantCode(String v) { merchantCode = v; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String v) { currencyCode = v; }
    public Integer getRecordCount() { return recordCount; }
    public void setRecordCount(Integer v) { recordCount = v; }
    public BigDecimal getGrossAmount() { return grossAmount; }
    public void setGrossAmount(BigDecimal v) { grossAmount = v; }
    public BigDecimal getAcquirerFeeAmount() { return acquirerFeeAmount; }
    public void setAcquirerFeeAmount(BigDecimal v) { acquirerFeeAmount = v; }
    public BigDecimal getNetworkFeeAmount() { return networkFeeAmount; }
    public void setNetworkFeeAmount(BigDecimal v) { networkFeeAmount = v; }
    public BigDecimal getTaxAmount() { return taxAmount; }
    public void setTaxAmount(BigDecimal v) { taxAmount = v; }
    public BigDecimal getNetSettlementAmount() { return netSettlementAmount; }
    public void setNetSettlementAmount(BigDecimal v) { netSettlementAmount = v; }
    public String getSettlementStatus() { return settlementStatus; }
    public void setSettlementStatus(String v) { settlementStatus = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getSettledAt() { return settledAt; }
    public void setSettledAt(LocalDateTime v) { settledAt = v; }
}
