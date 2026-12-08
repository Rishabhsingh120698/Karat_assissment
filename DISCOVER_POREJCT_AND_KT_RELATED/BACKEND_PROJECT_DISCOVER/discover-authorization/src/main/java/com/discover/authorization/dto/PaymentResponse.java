
package com.discover.authorization.dto;

public class PaymentResponse {

    private String transactionReference;

    private String status;

    private String responseCode;

    private String authorizationId;

    private String responseMessage;

    public PaymentResponse() {
    }

    public PaymentResponse(
            String transactionReference,
            String status,
            String responseCode,
            String authorizationId,
            String responseMessage) {

        this.transactionReference = transactionReference;
        this.status = status;
        this.responseCode = responseCode;
        this.authorizationId = authorizationId;
        this.responseMessage = responseMessage;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(String responseCode) {
        this.responseCode = responseCode;
    }

    public String getAuthorizationId() {
        return authorizationId;
    }

    public void setAuthorizationId(String authorizationId) {
        this.authorizationId = authorizationId;
    }

    public String getResponseMessage() {
        return responseMessage;
    }

    public void setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
    }
}
