package com.discover.authorization.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentRefundResponse {
    private Long refundId;
    private Long authorizationTransactionId;
    private Long holdId;
    private Long accountId;
    private String refundReference;
    private BigDecimal refundAmount;
    private String currencyCode;
    private String refundStatus;
    private String refundReason;
    private Long ledgerEntryId;
    private BigDecimal accountBalanceAfterRefund;
    private LocalDateTime createdAt;

    public PaymentRefundResponse() { }
    public PaymentRefundResponse(Long refundId, Long authorizationTransactionId, Long holdId,
            Long accountId, String refundReference, BigDecimal refundAmount, String currencyCode,
            String refundStatus, String refundReason, Long ledgerEntryId,
            BigDecimal accountBalanceAfterRefund, LocalDateTime createdAt) {
        this.refundId = refundId;
        this.authorizationTransactionId = authorizationTransactionId;
        this.holdId = holdId;
        this.accountId = accountId;
        this.refundReference = refundReference;
        this.refundAmount = refundAmount;
        this.currencyCode = currencyCode;
        this.refundStatus = refundStatus;
        this.refundReason = refundReason;
        this.ledgerEntryId = ledgerEntryId;
        this.accountBalanceAfterRefund = accountBalanceAfterRefund;
        this.createdAt = createdAt;
    }
    public Long getRefundId() { return refundId; }
    public void setRefundId(Long value) { this.refundId = value; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public void setAuthorizationTransactionId(Long value) { this.authorizationTransactionId = value; }
    public Long getHoldId() { return holdId; }
    public void setHoldId(Long value) { this.holdId = value; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long value) { this.accountId = value; }
    public String getRefundReference() { return refundReference; }
    public void setRefundReference(String value) { this.refundReference = value; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal value) { this.refundAmount = value; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String value) { this.currencyCode = value; }
    public String getRefundStatus() { return refundStatus; }
    public void setRefundStatus(String value) { this.refundStatus = value; }
    public String getRefundReason() { return refundReason; }
    public void setRefundReason(String value) { this.refundReason = value; }
    public Long getLedgerEntryId() { return ledgerEntryId; }
    public void setLedgerEntryId(Long value) { this.ledgerEntryId = value; }
    public BigDecimal getAccountBalanceAfterRefund() { return accountBalanceAfterRefund; }
    public void setAccountBalanceAfterRefund(BigDecimal value) { this.accountBalanceAfterRefund = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = value; }
}
