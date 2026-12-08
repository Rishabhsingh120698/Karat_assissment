package com.discover.authorization.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "payment_refunds", uniqueConstraints = {
    @UniqueConstraint(name = "uk_refund_reference", columnNames = "refund_reference")
}, indexes = {
    @Index(name = "idx_refund_authorization", columnList = "authorization_transaction_id")
})
public class PaymentRefund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "refund_id")
    private Long refundId;

    @Column(name = "authorization_transaction_id", nullable = false)
    private Long authorizationTransactionId;

    @Column(name = "hold_id", nullable = false)
    private Long holdId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(name = "refund_reference", nullable = false, length = 100)
    private String refundReference;

    @Column(name = "refund_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal refundAmount;

    @Column(name = "refund_status", nullable = false, length = 20)
    private String refundStatus;

    @Column(name = "refund_reason", nullable = false, length = 250)
    private String refundReason;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public PaymentRefund() { }

    @PrePersist
    public void beforeInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (refundStatus == null) refundStatus = "COMPLETED";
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
    public String getRefundStatus() { return refundStatus; }
    public void setRefundStatus(String value) { this.refundStatus = value; }
    public String getRefundReason() { return refundReason; }
    public void setRefundReason(String value) { this.refundReason = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime value) { this.createdAt = value; }
}
