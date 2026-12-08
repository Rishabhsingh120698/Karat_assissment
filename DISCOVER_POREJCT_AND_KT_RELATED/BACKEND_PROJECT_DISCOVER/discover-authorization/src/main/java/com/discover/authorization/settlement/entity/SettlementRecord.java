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
@Table(name = "settlement_records",
        uniqueConstraints = {
            @UniqueConstraint(name = "uk_settlement_clearing_record", columnNames = "clearing_record_id"),
            @UniqueConstraint(name = "uk_settlement_record_reference", columnNames = "settlement_record_reference")
        },
        indexes = @Index(name = "idx_settlement_record_batch", columnList = "settlement_batch_id"))
public class SettlementRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "settlement_record_id")
    private Long settlementRecordId;

    @Column(name = "settlement_batch_id", nullable = false)
    private Long settlementBatchId;

    @Column(name = "clearing_record_id", nullable = false)
    private Long clearingRecordId;

    @Column(name = "settlement_record_reference", nullable = false, length = 110)
    private String settlementRecordReference;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal grossAmount;

    @Column(name = "acquirer_fee_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal acquirerFeeAmount;

    @Column(name = "network_fee_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal networkFeeAmount;

    @Column(name = "tax_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal taxAmount;

    @Column(name = "net_settlement_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal netSettlementAmount;

    @Column(name = "record_status", nullable = false, length = 20)
    private String recordStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public SettlementRecord() { }

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (recordStatus == null) recordStatus = "PENDING";
    }

    public Long getSettlementRecordId() { return settlementRecordId; }
    public Long getSettlementBatchId() { return settlementBatchId; }
    public void setSettlementBatchId(Long v) { settlementBatchId = v; }
    public Long getClearingRecordId() { return clearingRecordId; }
    public void setClearingRecordId(Long v) { clearingRecordId = v; }
    public String getSettlementRecordReference() { return settlementRecordReference; }
    public void setSettlementRecordReference(String v) { settlementRecordReference = v; }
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
    public String getRecordStatus() { return recordStatus; }
    public void setRecordStatus(String v) { recordStatus = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
