
package com.discover.authorization.entity;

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
@Table(
    name = "authorization_holds",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_hold_authorization_transaction",
            columnNames = "authorization_transaction_id"
        )
    },
    indexes = {
        @Index(
            name = "idx_hold_account_status",
            columnList = "account_id, hold_status"
        )
    }
)
public class AuthorizationHold {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long holdId;

    @Column(name = "authorization_transaction_id",
            nullable = false)
    private Long authorizationTransactionId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "hold_amount",
            nullable = false,
            precision = 19,
            scale = 2)
    private BigDecimal holdAmount;

    @Column(name = "hold_status",
            nullable = false,
            length = 20)
    private String holdStatus;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    public AuthorizationHold() {
    }

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (holdStatus == null) {
            holdStatus = "ACTIVE";
        }
    }

    public Long getHoldId() {
        return holdId;
    }

    public void setHoldId(Long holdId) {
        this.holdId = holdId;
    }

    public Long getAuthorizationTransactionId() {
        return authorizationTransactionId;
    }

    public void setAuthorizationTransactionId(
            Long authorizationTransactionId) {
        this.authorizationTransactionId =
                authorizationTransactionId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getHoldAmount() {
        return holdAmount;
    }

    public void setHoldAmount(BigDecimal holdAmount) {
        this.holdAmount = holdAmount;
    }

    public String getHoldStatus() {
        return holdStatus;
    }

    public void setHoldStatus(String holdStatus) {
        this.holdStatus = holdStatus;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
