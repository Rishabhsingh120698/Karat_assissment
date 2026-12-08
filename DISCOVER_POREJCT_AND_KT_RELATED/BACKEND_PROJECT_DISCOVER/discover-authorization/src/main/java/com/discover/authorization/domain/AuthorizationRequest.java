
package com.discover.authorization.domain;

import java.math.BigDecimal;

public class AuthorizationRequest {

    private String cardNumber;

    private String processingCode;

    private BigDecimal transactionAmount;

    public AuthorizationRequest() {
    }

    public AuthorizationRequest(
            String cardNumber,
            String processingCode,
            BigDecimal transactionAmount) {

        this.cardNumber = cardNumber;
        this.processingCode = processingCode;
        this.transactionAmount = transactionAmount;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getProcessingCode() {
        return processingCode;
    }

    public void setProcessingCode(String processingCode) {
        this.processingCode = processingCode;
    }

    public BigDecimal getTransactionAmount() {
        return transactionAmount;
    }

    public void setTransactionAmount(BigDecimal transactionAmount) {
        this.transactionAmount = transactionAmount;
    }

    @Override
    public String toString() {
        return "AuthorizationRequest{" +
                "cardNumber='[MASKED]'" +
                ", processingCode='" + processingCode + '\'' +
                ", transactionAmount=" + transactionAmount +
                '}';
    }
}
