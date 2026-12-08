package com.discover.authorization.history.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TransactionHistoryResponse {
    private Long authorizationTransactionId;
    private String transactionReference;
    private Long accountId;
    private Long cardId;
    private BigDecimal amount;
    private String currencyCode;
    private String merchantId;
    private String transactionType;
    private String status;
    private String responseCode;
    private String responseMessage;
    private LocalDateTime processedAt;

    public TransactionHistoryResponse(Long id, String reference, Long accountId, Long cardId,
            BigDecimal amount, String currencyCode, String merchantId, String transactionType,
            String status, String responseCode, String responseMessage, LocalDateTime processedAt) {
        this.authorizationTransactionId = id;
        this.transactionReference = reference;
        this.accountId = accountId;
        this.cardId = cardId;
        this.amount = amount;
        this.currencyCode = currencyCode;
        this.merchantId = merchantId;
        this.transactionType = transactionType;
        this.status = status;
        this.responseCode = responseCode;
        this.responseMessage = responseMessage;
        this.processedAt = processedAt;
    }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public String getTransactionReference() { return transactionReference; }
    public Long getAccountId() { return accountId; }
    public Long getCardId() { return cardId; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrencyCode() { return currencyCode; }
    public String getMerchantId() { return merchantId; }
    public String getTransactionType() { return transactionType; }
    public String getStatus() { return status; }
    public String getResponseCode() { return responseCode; }
    public String getResponseMessage() { return responseMessage; }
    public LocalDateTime getProcessedAt() { return processedAt; }
}
