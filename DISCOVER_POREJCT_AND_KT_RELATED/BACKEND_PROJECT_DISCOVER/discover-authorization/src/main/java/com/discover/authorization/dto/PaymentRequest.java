
package com.discover.authorization.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PaymentRequest {

    @NotBlank(message = "Card number is required")
    @Size(min = 13, max = 19,
          message = "Card number must contain 13 to 19 digits")
    private String cardNumber;

    @NotNull(message = "Transaction amount is required")
    @DecimalMin(value = "0.01",
                message = "Transaction amount must be greater than zero")
    private BigDecimal amount;

    @NotBlank(message = "Currency is required")
    @Size(min = 3, max = 3,
          message = "Currency must contain exactly 3 characters")
    private String currency;

    @NotBlank(message = "Merchant ID is required")
    private String merchantId;

    @NotBlank(message = "Transaction reference is required")
    private String transactionReference;

    public PaymentRequest() {
    }

    public PaymentRequest(
            String cardNumber,
            BigDecimal amount,
            String currency,
            String merchantId,
            String transactionReference) {

        this.cardNumber = cardNumber;
        this.amount = amount;
        this.currency = currency;
        this.merchantId = merchantId;
        this.transactionReference = transactionReference;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getMerchantId() {
        return merchantId;
    }

    public void setMerchantId(String merchantId) {
        this.merchantId = merchantId;
    }

    public String getTransactionReference() {
        return transactionReference;
    }

    public void setTransactionReference(String transactionReference) {
        this.transactionReference = transactionReference;
    }
}
