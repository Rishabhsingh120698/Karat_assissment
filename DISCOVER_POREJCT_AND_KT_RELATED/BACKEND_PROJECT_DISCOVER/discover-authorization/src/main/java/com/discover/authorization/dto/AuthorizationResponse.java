
package com.discover.authorization.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class AuthorizationResponse {

    private Long authorizationTransactionId;
    private String transactionReference;
    private String authorizationStatus;
    private String responseCode;
    private String responseMessage;
    private BigDecimal transactionAmount;
    private String currencyCode;
    private String authorizationId;
    private LocalDateTime processedAt;

    public AuthorizationResponse() {
    }

    public AuthorizationResponse(
            Long authorizationTransactionId,
            String transactionReference,
            String authorizationStatus,
            String responseCode,
            String responseMessage,
            BigDecimal transactionAmount,
            String currencyCode,
            String authorizationId,
            LocalDateTime processedAt) {

        this.authorizationTransactionId = authorizationTransactionId;
        this.transactionReference = transactionReference;
        this.authorizationStatus = authorizationStatus;
        this.responseCode = responseCode;
        this.responseMessage = responseMessage;
        this.transactionAmount = transactionAmount;
        this.currencyCode = currencyCode;
        this.authorizationId = authorizationId;
        this.processedAt = processedAt;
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
