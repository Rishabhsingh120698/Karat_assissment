package com.discover.authorization.clearing.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ClearingRecordResponse {
    private Long clearingRecordId;
    private Long clearingBatchId;
    private Long captureLedgerEntryId;
    private Long authorizationTransactionId;
    private Long holdId;
    private String merchantId;
    private String clearingRecordReference;
    private BigDecimal amount;
    private String currencyCode;
    private String captureReference;
    private String recordStatus;
    private LocalDateTime capturedAt;
    private LocalDateTime createdAt;

    public ClearingRecordResponse(Long id, Long batchId, Long ledgerId, Long authId, Long holdId,
            String merchantId, String reference, BigDecimal amount, String currency,
            String captureReference, String status, LocalDateTime capturedAt, LocalDateTime createdAt) {
        this.clearingRecordId = id; this.clearingBatchId = batchId; this.captureLedgerEntryId = ledgerId;
        this.authorizationTransactionId = authId; this.holdId = holdId; this.merchantId = merchantId;
        this.clearingRecordReference = reference; this.amount = amount; this.currencyCode = currency;
        this.captureReference = captureReference; this.recordStatus = status;
        this.capturedAt = capturedAt; this.createdAt = createdAt;
    }
    public Long getClearingRecordId() { return clearingRecordId; }
    public Long getClearingBatchId() { return clearingBatchId; }
    public Long getCaptureLedgerEntryId() { return captureLedgerEntryId; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public Long getHoldId() { return holdId; }
    public String getMerchantId() { return merchantId; }
    public String getClearingRecordReference() { return clearingRecordReference; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrencyCode() { return currencyCode; }
    public String getCaptureReference() { return captureReference; }
    public String getRecordStatus() { return recordStatus; }
    public LocalDateTime getCapturedAt() { return capturedAt; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
