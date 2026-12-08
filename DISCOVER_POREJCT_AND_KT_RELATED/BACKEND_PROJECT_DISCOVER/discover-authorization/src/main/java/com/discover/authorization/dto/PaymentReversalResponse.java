package com.discover.authorization.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentReversalResponse {
    private Long reversalId;
    private Long authorizationTransactionId;
    private Long holdId;
    private Long accountId;
    private String reversalReference;
    private BigDecimal reversalAmount;
    private String reversalStatus;
    private String reversalReason;
    private String holdStatus;
    private LocalDateTime createdAt;

    public PaymentReversalResponse() {}
    public PaymentReversalResponse(Long reversalId, Long authorizationTransactionId,
            Long holdId, Long accountId, String reversalReference, BigDecimal reversalAmount,
            String reversalStatus, String reversalReason, String holdStatus, LocalDateTime createdAt) {
        this.reversalId = reversalId;
        this.authorizationTransactionId = authorizationTransactionId;
        this.holdId = holdId;
        this.accountId = accountId;
        this.reversalReference = reversalReference;
        this.reversalAmount = reversalAmount;
        this.reversalStatus = reversalStatus;
        this.reversalReason = reversalReason;
        this.holdStatus = holdStatus;
        this.createdAt = createdAt;
    }
    public Long getReversalId() { return reversalId; }
    public void setReversalId(Long value) { this.reversalId = value; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public void setAuthorizationTransactionId(Long value) { this.authorizationTransactionId = value; }
    public Long getHoldId() { return holdId; }
    public void setHoldId(Long value) { this.holdId = value; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long value) { this.accountId = value; }
    public String getReversalReference() { return reversalReference; }
    public void setReversalReference(String value) { this.reversalReference = value; }
    public BigDecimal getReversalAmount() { return reversalAmount; }
    public void setReversalAmount(BigDecimal value) { this.reversalAmount = value; }
    public String getReversalStatus() { return reversalStatus; }
    public void setReversalStatus(String value) { this.reversalStatus = value; }
    public String getReversalReason() { return reversalReason; }
    public void setReversalReason(String value) { this.reversalReason = value; }
    public String getHoldStatus() { return holdStatus; }
    public void setHoldStatus(String value) { this.holdStatus = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = value; }
}
