
package com.discover.authorization.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cards")
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long cardId;

    @Column(nullable = false, unique = true, length = 100)
    private String cardToken;

    @Column(nullable = false, length = 25)
    private String maskedCardNumber;

    @Column(nullable = false, length = 20)
    private String cardType;

    @Column(nullable = false, length = 20)
    private String cardStatus;

    private Integer expiryMonth;

    private Integer expiryYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id")
    private Account account;

    public Card() {
    }

    // Constructor used by existing CardService
    public Card(
            String cardToken,
            String maskedCardNumber,
            String cardType,
            String cardStatus,
            Integer expiryMonth,
            Integer expiryYear,
            Customer customer) {

        this.cardToken = cardToken;
        this.maskedCardNumber = maskedCardNumber;
        this.cardType = cardType;
        this.cardStatus = cardStatus;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.customer = customer;
        this.account = null;
    }

    // Complete constructor
    public Card(
            Long cardId,
            String cardToken,
            String maskedCardNumber,
            String cardType,
            String cardStatus,
            Integer expiryMonth,
            Integer expiryYear,
            Customer customer,
            Account account) {

        this.cardId = cardId;
        this.cardToken = cardToken;
        this.maskedCardNumber = maskedCardNumber;
        this.cardType = cardType;
        this.cardStatus = cardStatus;
        this.expiryMonth = expiryMonth;
        this.expiryYear = expiryYear;
        this.customer = customer;
        this.account = account;
    }

    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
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

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Account getAccount() {
        return account;
    }

    public void setAccount(Account account) {
        this.account = account;
    }
}
