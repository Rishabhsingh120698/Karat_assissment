package com.discover.authorization.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PostCaptureReversalResponse {
    private Long reversalId;
    private Long authorizationTransactionId;
    private Long holdId;
    private Long accountId;
    private String reversalReference;
    private BigDecimal capturedAmount;
    private BigDecimal previouslyRefundedAmount;
    private BigDecimal reversalAmount;
    private String currencyCode;
    private String reversalStatus;
    private Long ledgerEntryId;
    private BigDecimal accountBalanceAfterReversal;
    private LocalDateTime createdAt;

    public PostCaptureReversalResponse(Long reversalId, Long authorizationTransactionId, Long holdId,
            Long accountId, String reversalReference, BigDecimal capturedAmount,
            BigDecimal previouslyRefundedAmount, BigDecimal reversalAmount, String currencyCode,
            String reversalStatus, Long ledgerEntryId, BigDecimal accountBalanceAfterReversal,
            LocalDateTime createdAt) {
        this.reversalId = reversalId; this.authorizationTransactionId = authorizationTransactionId;
        this.holdId = holdId; this.accountId = accountId; this.reversalReference = reversalReference;
        this.capturedAmount = capturedAmount; this.previouslyRefundedAmount = previouslyRefundedAmount;
        this.reversalAmount = reversalAmount; this.currencyCode = currencyCode;
        this.reversalStatus = reversalStatus; this.ledgerEntryId = ledgerEntryId;
        this.accountBalanceAfterReversal = accountBalanceAfterReversal; this.createdAt = createdAt;
    }
    public Long getReversalId() { return reversalId; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public Long getHoldId() { return holdId; }
    public Long getAccountId() { return accountId; }
    public String getReversalReference() { return reversalReference; }
    public BigDecimal getCapturedAmount() { return capturedAmount; }
    public BigDecimal getPreviouslyRefundedAmount() { return previouslyRefundedAmount; }
    public BigDecimal getReversalAmount() { return reversalAmount; }
    public String getCurrencyCode() { return currencyCode; }
    public String getReversalStatus() { return reversalStatus; }
    public Long getLedgerEntryId() { return ledgerEntryId; }
    public BigDecimal getAccountBalanceAfterReversal() { return accountBalanceAfterReversal; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
