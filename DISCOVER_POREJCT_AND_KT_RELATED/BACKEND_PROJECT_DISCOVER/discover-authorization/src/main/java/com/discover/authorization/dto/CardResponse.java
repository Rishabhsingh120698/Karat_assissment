
package com.discover.authorization.dto;

public class CardResponse {

    private Long cardId;
    private Long customerId;
    private String cardToken;
    private String maskedCardNumber;
    private String cardType;
    private String cardStatus;
    private Integer expiryMonth;
    private Integer expiryYear;

    public CardResponse() {
    }

    public CardResponse(Long cardId, Long customerId,
            String cardToken, String maskedCardNumber,
            String cardType, String cardStatus,
            Integer expiryMonth, Integer expiryYear) {

        this.cardId = cardId;
        this.customerId = customerId;
        this.cardToken = cardToken;
        this.maskedCardNumber = maskedCardNumber;
        this.cardType = cardType;
        this.cardStatus = cardStatus;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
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

    public String getCardToken() {
        return cardToken;
    }

    public void setCardToken(String cardToken) {
        this.cardToken = cardToken;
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

    public Integer getExpiryMonth() {
        return expiryMonth;
    }

    public void setExpiryMonth(Integer expiryMonth) {
        this.expiryMonth = expiryMonth;
    }

    public Integer getExpiryYear() {
        return expiryYear;
    }

    public void setExpiryYear(Integer expiryYear) {
        this.expiryYear = expiryYear;
    }
}
