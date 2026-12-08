package com.discover.authorization.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "post_capture_reversals", uniqueConstraints = {
    @UniqueConstraint(name = "uk_post_capture_reversal_reference", columnNames = "reversal_reference"),
    @UniqueConstraint(name = "uk_post_capture_reversal_authorization", columnNames = "authorization_transaction_id")
}, indexes = @Index(name = "idx_post_capture_reversal_account", columnList = "account_id"))
public class PostCaptureReversal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "post_capture_reversal_id")
    private Long postCaptureReversalId;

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

    public PostCaptureReversal() { }
    @PrePersist public void beforeInsert() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        if (reversalStatus == null) reversalStatus = "COMPLETED";
    }
    public Long getPostCaptureReversalId() { return postCaptureReversalId; }
    public void setPostCaptureReversalId(Long v) { postCaptureReversalId = v; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public void setAuthorizationTransactionId(Long v) { authorizationTransactionId = v; }
    public Long getHoldId() { return holdId; }
    public void setHoldId(Long v) { holdId = v; }
    public Long getAccountId() { return accountId; }
    public void setAccountId(Long v) { accountId = v; }
    public String getReversalReference() { return reversalReference; }
    public void setReversalReference(String v) { reversalReference = v; }
    public BigDecimal getReversalAmount() { return reversalAmount; }
    public void setReversalAmount(BigDecimal v) { reversalAmount = v; }
    public String getReversalStatus() { return reversalStatus; }
    public void setReversalStatus(String v) { reversalStatus = v; }
    public String getReversalReason() { return reversalReason; }
    public void setReversalReason(String v) { reversalReason = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime v) { createdAt = v; }
}
