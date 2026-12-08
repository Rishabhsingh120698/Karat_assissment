package com.discover.authorization.dto;

import java.math.BigDecimal;

public class LedgerSummaryResponse {
    private Long accountId;
    private String accountNumber;
    private String currencyCode;
    private BigDecimal currentAccountBalance;
    private BigDecimal totalDebits;
    private BigDecimal totalCredits;
    private long entryCount;

    public LedgerSummaryResponse() { }

    public LedgerSummaryResponse(Long accountId, String accountNumber,
            String currencyCode, BigDecimal currentAccountBalance,
            BigDecimal totalDebits, BigDecimal totalCredits, long entryCount) {
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.currencyCode = currencyCode;
        this.currentAccountBalance = currentAccountBalance;
        this.totalDebits = totalDebits;
        this.totalCredits = totalCredits;
        this.entryCount = entryCount;
    }

    public Long getAccountId() { return accountId; }
    public void setAccountId(Long value) { this.accountId = value; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String value) { this.accountNumber = value; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String value) { this.currencyCode = value; }
    public BigDecimal getCurrentAccountBalance() { return currentAccountBalance; }
    public void setCurrentAccountBalance(BigDecimal value) { this.currentAccountBalance = value; }
    public BigDecimal getTotalDebits() { return totalDebits; }
    public void setTotalDebits(BigDecimal value) { this.totalDebits = value; }
    public BigDecimal getTotalCredits() { return totalCredits; }
    public void setTotalCredits(BigDecimal value) { this.totalCredits = value; }
    public long getEntryCount() { return entryCount; }
    public void setEntryCount(long value) { this.entryCount = value; }
}
