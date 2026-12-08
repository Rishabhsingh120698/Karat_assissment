
package com.discover.authorization.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(
    name = "authorization_transactions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_authorization_transaction_reference",
            columnNames = "transaction_reference"
        )
    }
)
public class AuthorizationTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long authorizationTransactionId;

    @Column(name = "transaction_reference",
            nullable = false, unique = true, length = 100)
    private String transactionReference;

    @Column(name = "card_id")
    private Long cardId;

    @Column(name = "account_id")
    private Long accountId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal transactionAmount;

    @Column(nullable = false, length = 3)
    private String currencyCode;

    @Column(nullable = false, length = 50)
    private String merchantId;

    @Column(nullable = false, length = 4)
    private String merchantCategoryCode;

    @Column(nullable = false, length = 20)
    private String transactionType;

    @Column(nullable = false, length = 20)
    private String authorizationStatus;

    @Column(nullable = false, length = 5)
    private String responseCode;

    @Column(nullable = false, length = 150)
    private String responseMessage;

    @Column(length = 50)
    private String authorizationId;

    @Column(nullable = false)
    private LocalDateTime processedAt;

    public AuthorizationTransaction() {
    }

    public Long getAuthorizationTransactionId() {
        return authorizationTransactionId;
    }

    public void setAuthorizationTransactionId(Long id) {
        this.authorizationTransactionId = id;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String reference) {
        this.transactionReference = reference;
    }

    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public BigDecimal getTransactionAmount() {
        return transactionAmount;
    }

    public void setTransactionAmount(BigDecimal amount) {
        this.transactionAmount = amount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public void setCurrencyCode(String currencyCode) {
        this.currencyCode = currencyCode;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getMerchantCategoryCode() {
        return merchantCategoryCode;
    }

    public void setMerchantCategoryCode(String code) {
        this.merchantCategoryCode = code;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String type) {
        this.transactionType = type;
    }

    public String getAuthorizationStatus() {
        return authorizationStatus;
    }

    public void setAuthorizationStatus(String status) {
        this.authorizationStatus = status;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String code) {
        this.responseCode = code;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String message) {
        this.responseMessage = message;
    }

    public String getAuthorizationId() {
        return authorizationId;
    }

    public void setAuthorizationId(String authorizationId) {
        this.authorizationId = authorizationId;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }
}
