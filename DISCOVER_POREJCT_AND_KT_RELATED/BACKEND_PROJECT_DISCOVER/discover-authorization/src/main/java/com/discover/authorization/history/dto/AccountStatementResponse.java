package com.discover.authorization.history.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AccountStatementResponse {
    private Long ledgerEntryId;
    private String entryReference;
    private String sourceType;
    private Long sourceId;
    private String entryType;
    private BigDecimal amount;
    private String currencyCode;
    private String description;
    private LocalDateTime createdAt;

    public AccountStatementResponse(Long id, String reference, String sourceType, Long sourceId,
            String entryType, BigDecimal amount, String currencyCode, String description,
            LocalDateTime createdAt) {
        this.ledgerEntryId=id; this.entryReference=reference; this.sourceType=sourceType;
        this.sourceId=sourceId; this.entryType=entryType; this.amount=amount;
        this.currencyCode=currencyCode; this.description=description; this.createdAt=createdAt;
    }
    public Long getLedgerEntryId(){return ledgerEntryId;}
    public String getEntryReference(){return entryReference;}
    public String getSourceType(){return sourceType;}
    public Long getSourceId(){return sourceId;}
    public String getEntryType(){return entryType;}
    public BigDecimal getAmount(){return amount;}
    public String getCurrencyCode(){return currencyCode;}
    public String getDescription(){return description;}
    public LocalDateTime getCreatedAt(){return createdAt;}
}
