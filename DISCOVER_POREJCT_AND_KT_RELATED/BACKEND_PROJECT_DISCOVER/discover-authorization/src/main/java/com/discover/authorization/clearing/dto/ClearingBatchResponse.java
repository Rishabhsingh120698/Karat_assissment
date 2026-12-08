package com.discover.authorization.clearing.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ClearingBatchResponse {
    private Long clearingBatchId;
    private String batchReference;
    private LocalDate clearingDate;
    private String currencyCode;
    private Integer recordCount;
    private BigDecimal totalAmount;
    private String batchStatus;
    private LocalDateTime createdAt;

    public ClearingBatchResponse(Long id, String reference, LocalDate date, String currency,
            Integer count, BigDecimal total, String status, LocalDateTime createdAt) {
        this.clearingBatchId = id; this.batchReference = reference; this.clearingDate = date;
        this.currencyCode = currency; this.recordCount = count; this.totalAmount = total;
        this.batchStatus = status; this.createdAt = createdAt;
    }
    public Long getClearingBatchId() { return clearingBatchId; }
    public String getBatchReference() { return batchReference; }
    public LocalDate getClearingDate() { return clearingDate; }
    public String getCurrencyCode() { return currencyCode; }
    public Integer getRecordCount() { return recordCount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getBatchStatus() { return batchStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
