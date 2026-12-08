
package com.discover.authorization.domain;

import java.math.BigDecimal;

public class AuthorizationResponse {

    private String transactionStatus;

    private String responseCode;

    private String responseMessage;

    private String authorizationId;

    private BigDecimal transactionAmount;

    public AuthorizationResponse() {
    }

    public AuthorizationResponse(
            String transactionStatus,
            String responseCode,
            String responseMessage,
            String authorizationId,
            BigDecimal transactionAmount) {

        this.transactionStatus = transactionStatus;
        this.responseCode = responseCode;
        this.responseMessage = responseMessage;
        this.authorizationId = authorizationId;
        this.transactionAmount = transactionAmount;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public void setTransactionStatus(String transactionStatus) {
        this.transactionStatus = transactionStatus;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }

    public String getAuthorizationId() {
        return authorizationId;
    }

    public void setAuthorizationId(String authorizationId) {
        this.authorizationId = authorizationId;
    }

    public BigDecimal getTransactionAmount() {
        return transactionAmount;
    }

    public void setTransactionAmount(BigDecimal transactionAmount) {
        this.transactionAmount = transactionAmount;
    }
}
