package com.discover.authorization.pos.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "pos_payments", uniqueConstraints = @UniqueConstraint(name = "uk_pos_payment_reference", columnNames = "transaction_reference"))
public class PosPayment {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pos_payment_id") private Long posPaymentId;
    @Column(name = "transaction_reference", nullable = false, unique = true, length = 100) private String transactionReference;
    @Column(name = "merchant_code", nullable = false, length = 40) private String merchantCode;
    @Column(name = "terminal_code", nullable = false, length = 40) private String terminalCode;
    @Column(name = "authorization_transaction_id") private Long authorizationTransactionId;
    @Column(name = "hold_id") private Long holdId;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 3) private String currencyCode;
    @Column(nullable = false, length = 24) private String status;
    @Column(length = 1000) private String message;
    @Column(name = "created_by", nullable = false, length = 80) private String createdBy;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private LocalDateTime updatedAt;
    @PrePersist void onCreate() { LocalDateTime now=LocalDateTime.now(); if(createdAt==null)createdAt=now; if(updatedAt==null)updatedAt=now; }
    @PreUpdate void onUpdate() { updatedAt=LocalDateTime.now(); }
    public Long getPosPaymentId(){return posPaymentId;} public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;}
    public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;} public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;}
    public Long getAuthorizationTransactionId(){return authorizationTransactionId;} public void setAuthorizationTransactionId(Long v){authorizationTransactionId=v;} public Long getHoldId(){return holdId;} public void setHoldId(Long v){holdId=v;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;} public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;} public String getMessage(){return message;} public void setMessage(String v){message=v;}
    public String getCreatedBy(){return createdBy;} public void setCreatedBy(String v){createdBy=v;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
