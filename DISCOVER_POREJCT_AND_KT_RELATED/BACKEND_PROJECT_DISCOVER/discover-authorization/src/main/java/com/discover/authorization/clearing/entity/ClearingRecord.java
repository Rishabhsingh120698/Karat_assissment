package com.discover.authorization.clearing.entity;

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
@Table(name = "clearing_records",
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_clearing_capture_ledger", columnNames = "capture_ledger_entry_id"),
        @UniqueConstraint(name = "uk_clearing_record_reference", columnNames = "clearing_record_reference")
    },
    indexes = {
        @Index(name = "idx_clearing_record_batch", columnList = "clearing_batch_id"),
        @Index(name = "idx_clearing_record_auth", columnList = "authorization_transaction_id")
    })
public class ClearingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "clearing_record_id")
    private Long clearingRecordId;

    @Column(name = "clearing_batch_id", nullable = false)
    private Long clearingBatchId;

    @Column(name = "capture_ledger_entry_id", nullable = false)
    private Long captureLedgerEntryId;

    @Column(name = "authorization_transaction_id", nullable = false)
    private Long authorizationTransactionId;

    @Column(name = "hold_id", nullable = false)
    private Long holdId;

    @Column(name = "merchant_id", nullable = false, length = 50)
    private String merchantId;

    @Column(name = "clearing_record_reference", nullable = false, length = 100)
    private String clearingRecordReference;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "capture_reference", nullable = false, length = 100)
    private String captureReference;

    @Column(name = "record_status", nullable = false, length = 30)
    private String recordStatus;

    @Column(name = "captured_at", nullable = false)
    private LocalDateTime capturedAt;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public ClearingRecord() { }

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (recordStatus == null) recordStatus = "READY_FOR_SETTLEMENT";
    }

    public Long getClearingRecordId() { return clearingRecordId; }
    public void setClearingRecordId(Long id) { this.clearingRecordId = id; }
    public Long getClearingBatchId() { return clearingBatchId; }
    public void setClearingBatchId(Long id) { this.clearingBatchId = id; }
    public Long getCaptureLedgerEntryId() { return captureLedgerEntryId; }
    public void setCaptureLedgerEntryId(Long id) { this.captureLedgerEntryId = id; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public void setAuthorizationTransactionId(Long id) { this.authorizationTransactionId = id; }
    public Long getHoldId() { return holdId; }
    public void setHoldId(Long holdId) { this.holdId = holdId; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String merchantId) { this.merchantId = merchantId; }
    public String getClearingRecordReference() { return clearingRecordReference; }
    public void setClearingRecordReference(String reference) { this.clearingRecordReference = reference; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public String getCaptureReference() { return captureReference; }
    public void setCaptureReference(String captureReference) { this.captureReference = captureReference; }
    public String getRecordStatus() { return recordStatus; }
    public void setRecordStatus(String recordStatus) { this.recordStatus = recordStatus; }
    public LocalDateTime getCapturedAt() { return capturedAt; }
    public void setCapturedAt(LocalDateTime capturedAt) { this.capturedAt = capturedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
