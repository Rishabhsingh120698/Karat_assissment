package com.discover.authorization.dto;

import java.math.BigDecimal;

public class AvailableBalanceResponse {

    private Long accountId;
    private String accountNumber;
    private String currencyCode;
    private BigDecimal ledgerBalance;
    private BigDecimal activeHoldAmount;
    private BigDecimal availableBalance;

    public AvailableBalanceResponse() { }

    public AvailableBalanceResponse(Long accountId, String accountNumber,
            String currencyCode, BigDecimal ledgerBalance,
            BigDecimal activeHoldAmount, BigDecimal availableBalance) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.currencyCode = currencyCode;
        this.ledgerBalance = ledgerBalance;
        this.activeHoldAmount = activeHoldAmount;
        this.availableBalance = availableBalance;
    }

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long accountId) { this.accountId = accountId; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public BigDecimal getLedgerBalance() { return ledgerBalance; }
    public void setLedgerBalance(BigDecimal ledgerBalance) { this.ledgerBalance = ledgerBalance; }
    public BigDecimal getActiveHoldAmount() { return activeHoldAmount; }
    public void setActiveHoldAmount(BigDecimal activeHoldAmount) { this.activeHoldAmount = activeHoldAmount; }
    public BigDecimal getAvailableBalance() { return availableBalance; }
    public void setAvailableBalance(BigDecimal availableBalance) { this.availableBalance = availableBalance; }
}
