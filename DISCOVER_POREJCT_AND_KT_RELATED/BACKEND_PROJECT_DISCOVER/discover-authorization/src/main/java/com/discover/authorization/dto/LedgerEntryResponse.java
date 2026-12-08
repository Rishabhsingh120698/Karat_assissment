package com.discover.authorization.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LedgerEntryResponse {
    private Long ledgerEntryId;
    private Long accountId;
    private Long authorizationTransactionId;
    private Long holdId;
    private String entryReference;
    private String sourceType;
    private Long sourceId;
    private String entryType;
    private BigDecimal amount;
    private String currencyCode;
    private String description;
    private LocalDateTime createdAt;

    public LedgerEntryResponse() { }

    public LedgerEntryResponse(Long ledgerEntryId, Long accountId,
            Long authorizationTransactionId, Long holdId, String entryReference,
            String sourceType, Long sourceId, String entryType, BigDecimal amount,
            String currencyCode, String description, LocalDateTime createdAt) {
        this.ledgerEntryId = ledgerEntryId;
        this.accountId = accountId;
        this.authorizationTransactionId = authorizationTransactionId;
        this.holdId = holdId;
        this.entryReference = entryReference;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.entryType = entryType;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.description = description;
        this.createdAt = createdAt;
    }

    public Long getLedgerEntryId() { return ledgerEntryId; }
    public void setLedgerEntryId(Long value) { this.ledgerEntryId = value; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long value) { this.accountId = value; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public void setAuthorizationTransactionId(Long value) { this.authorizationTransactionId = value; }
    public Long getHoldId() { return holdId; }
    public void setHoldId(Long value) { this.holdId = value; }
    public String getEntryReference() { return entryReference; }
    public void setEntryReference(String value) { this.entryReference = value; }
    public String getSourceType() { return sourceType; }
    public void setSourceType(String value) { this.sourceType = value; }
    public Long getSourceId() { return sourceId; }
    public void setSourceId(Long value) { this.sourceId = value; }
    public String getEntryType() { return entryType; }
    public void setEntryType(String value) { this.entryType = value; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal value) { this.amount = value; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String value) { this.currencyCode = value; }
    public String getDescription() { return description; }
    public void setDescription(String value) { this.description = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = value; }
}
