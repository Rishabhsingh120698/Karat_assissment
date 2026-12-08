package com.discover.authorization.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AuthorizationHoldResponse {

    private Long holdId;
    private Long authorizationTransactionId;
    private Long accountId;
    private BigDecimal holdAmount;
    private String holdStatus;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;

    public AuthorizationHoldResponse() { }

    public AuthorizationHoldResponse(Long holdId, Long authorizationTransactionId,
            Long accountId, BigDecimal holdAmount, String holdStatus,
            LocalDateTime createdAt, LocalDateTime expiresAt) {
        this.holdId = holdId;
        this.authorizationTransactionId = authorizationTransactionId;
        this.accountId = accountId;
        this.holdAmount = holdAmount;
        this.holdStatus = holdStatus;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
    }

    public Long getHoldId() { return holdId; }
    public void setHoldId(Long holdId) { this.holdId = holdId; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public void setAuthorizationTransactionId(Long id) { this.authorizationTransactionId = id; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public BigDecimal getHoldAmount() { return holdAmount; }
    public void setHoldAmount(BigDecimal holdAmount) { this.holdAmount = holdAmount; }
    public String getHoldStatus() { return holdStatus; }
    public void setHoldStatus(String holdStatus) { this.holdStatus = holdStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}
