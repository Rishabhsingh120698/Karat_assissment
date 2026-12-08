package com.discover.authorization.risk.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Simulator request. Accepts a token only; never send or store a raw PAN.
 */
public class RiskAssessmentRequest {

    @NotBlank
    @Size(max = 100)
    private String transactionReference;

    @NotBlank
    @Size(max = 100)
    private String cardToken;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal transactionAmount;

    @NotBlank
    @Pattern(regexp = "[A-Z]{3}")
    private String currencyCode;

    @NotBlank
    @Size(max = 50)
    private String merchantId;

    @NotBlank
    @Pattern(regexp = "[0-9]{4}")
    private String merchantCategoryCode;

    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String value) { this.transactionReference = value; }
    public String getCardToken() { return cardToken; }
    public void setCardToken(String value) { this.cardToken = value; }
    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(BigDecimal value) { this.transactionAmount = value; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String value) { this.currencyCode = value; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String value) { this.merchantId = value; }
    public String getMerchantCategoryCode() { return merchantCategoryCode; }
    public void setMerchantCategoryCode(String value) { this.merchantCategoryCode = value; }
}
