
package com.discover.authorization.dto;

public class CardAccountMappingResponse {

    private Long cardId;
    private Long customerId;
    private Long accountId;
    private String accountNumber;
    private String maskedCardNumber;
    private String cardType;
    private String cardStatus;

    public CardAccountMappingResponse() {
    }

    public CardAccountMappingResponse(
            Long cardId,
            Long customerId,
            Long accountId,
            String accountNumber,
            String maskedCardNumber,
            String cardType,
            String cardStatus) {

        this.cardId = cardId;
        this.customerId = customerId;
        this.accountId = accountId;
        this.accountNumber = accountNumber;
        this.maskedCardNumber = maskedCardNumber;
        this.cardType = cardType;
        this.cardStatus = cardStatus;
    }

    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getMaskedCardNumber() {
        return maskedCardNumber;
    }

    public void setMaskedCardNumber(String maskedCardNumber) {
        this.maskedCardNumber = maskedCardNumber;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardStatus() {
        return cardStatus;
    }

    public void setCardStatus(String cardStatus) {
        this.cardStatus = cardStatus;
    }
}
