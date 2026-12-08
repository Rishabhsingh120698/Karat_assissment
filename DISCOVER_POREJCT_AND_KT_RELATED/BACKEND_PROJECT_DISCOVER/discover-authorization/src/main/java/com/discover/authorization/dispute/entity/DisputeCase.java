package com.discover.authorization.dispute.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "dispute_cases", uniqueConstraints = {
    @UniqueConstraint(name = "uk_dispute_reference", columnNames = "dispute_reference"),
    @UniqueConstraint(name = "uk_dispute_authorization", columnNames = "authorization_transaction_id")
})
public class DisputeCase {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "dispute_id") private Long disputeId;
    @Column(name = "dispute_reference", nullable = false, length = 80) private String disputeReference;
    @Column(name = "authorization_transaction_id", nullable = false) private Long authorizationTransactionId;
    @Column(name = "transaction_reference", nullable = false, length = 100) private String transactionReference;
    @Column(name = "disputed_amount", nullable = false, precision = 19, scale = 2) private BigDecimal disputedAmount;
    @Column(name = "currency_code", nullable = false, length = 3) private String currencyCode;
    @Column(name = "reason_code", nullable = false, length = 40) private String reasonCode;
    @Column(name = "cardholder_explanation", nullable = false, length = 1000) private String cardholderExplanation;
    @Column(nullable = false, length = 30) private String status;
    @Column(name = "resolution", length = 1000) private String resolution;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
    @Column(name = "resolved_at") private LocalDateTime resolvedAt;
    public DisputeCase() {}
    @PrePersist public void beforeInsert() { LocalDateTime now=LocalDateTime.now(); if(createdAt==null)createdAt=now; if(updatedAt==null)updatedAt=now; if(status==null)status="OPEN"; }
    @PreUpdate public void beforeUpdate() { updatedAt=LocalDateTime.now(); }
    public Long getDisputeId(){return disputeId;} public String getDisputeReference(){return disputeReference;} public void setDisputeReference(String v){disputeReference=v;}
    public Long getAuthorizationTransactionId(){return authorizationTransactionId;} public void setAuthorizationTransactionId(Long v){authorizationTransactionId=v;}
    public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;}
    public BigDecimal getDisputedAmount(){return disputedAmount;} public void setDisputedAmount(BigDecimal v){disputedAmount=v;}
    public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
    public String getReasonCode(){return reasonCode;} public void setReasonCode(String v){reasonCode=v;}
    public String getCardholderExplanation(){return cardholderExplanation;} public void setCardholderExplanation(String v){cardholderExplanation=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public String getResolution(){return resolution;} public void setResolution(String v){resolution=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;} public LocalDateTime getResolvedAt(){return resolvedAt;} public void setResolvedAt(LocalDateTime v){resolvedAt=v;}
}
