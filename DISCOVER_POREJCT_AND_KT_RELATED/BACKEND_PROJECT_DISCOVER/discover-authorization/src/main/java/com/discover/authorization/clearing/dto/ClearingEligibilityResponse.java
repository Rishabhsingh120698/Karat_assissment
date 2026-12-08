package com.discover.authorization.clearing.dto;

import java.math.BigDecimal;

public class ClearingEligibilityResponse {
    private String currencyCode;
    private long eligibleRecordCount;
    private BigDecimal eligibleTotalAmount;

    public ClearingEligibilityResponse(String currencyCode, long count, BigDecimal total) {
        this.currencyCode = currencyCode; this.eligibleRecordCount = count;
        this.eligibleTotalAmount = total;
    }
    public String getCurrencyCode() { return currencyCode; }
    public long getEligibleRecordCount() { return eligibleRecordCount; }
    public BigDecimal getEligibleTotalAmount() { return eligibleTotalAmount; }
}
