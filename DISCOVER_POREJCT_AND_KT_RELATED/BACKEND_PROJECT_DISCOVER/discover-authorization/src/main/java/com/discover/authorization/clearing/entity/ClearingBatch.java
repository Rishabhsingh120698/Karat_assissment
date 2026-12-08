package com.discover.authorization.clearing.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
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
@Table(name = "clearing_batches",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_clearing_batch_reference", columnNames = "batch_reference"),
    indexes = @Index(name = "idx_clearing_batch_date_status",
        columnList = "clearing_date, batch_status"))
public class ClearingBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "clearing_batch_id")
    private Long clearingBatchId;

    @Column(name = "batch_reference", nullable = false, length = 80)
    private String batchReference;

    @Column(name = "clearing_date", nullable = false)
    private LocalDate clearingDate;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "record_count", nullable = false)
    private Integer recordCount;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "batch_status", nullable = false, length = 30)
    private String batchStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public ClearingBatch() { }

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (batchStatus == null) batchStatus = "GENERATED";
        if (recordCount == null) recordCount = 0;
        if (totalAmount == null) totalAmount = BigDecimal.ZERO;
    }

    public Long getClearingBatchId() { return clearingBatchId; }
    public void setClearingBatchId(Long id) { this.clearingBatchId = id; }
    public String getBatchReference() { return batchReference; }
    public void setBatchReference(String reference) { this.batchReference = reference; }
    public LocalDate getClearingDate() { return clearingDate; }
    public void setClearingDate(LocalDate date) { this.clearingDate = date; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public Integer getRecordCount() { return recordCount; }
    public void setRecordCount(Integer recordCount) { this.recordCount = recordCount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getBatchStatus() { return batchStatus; }
    public void setBatchStatus(String batchStatus) { this.batchStatus = batchStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
