package com.discover.authorization.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "payment_reversals", uniqueConstraints = {
    @UniqueConstraint(name = "uk_reversal_authorization", columnNames = "authorization_transaction_id"),
    @UniqueConstraint(name = "uk_reversal_reference", columnNames = "reversal_reference")
})
public class PaymentReversal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reversalId;

    @Column(name = "authorization_transaction_id", nullable = false)
    private Long authorizationTransactionId;

    @Column(name = "hold_id", nullable = false)
    private Long holdId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "reversal_reference", nullable = false, length = 100)
    private String reversalReference;

    @Column(name = "reversal_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal reversalAmount;

    @Column(name = "reversal_status", nullable = false, length = 20)
    private String reversalStatus;

    @Column(name = "reversal_reason", nullable = false, length = 250)
    private String reversalReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public PaymentReversal() {}

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (reversalStatus == null) reversalStatus = "COMPLETED";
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
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = value; }
}
