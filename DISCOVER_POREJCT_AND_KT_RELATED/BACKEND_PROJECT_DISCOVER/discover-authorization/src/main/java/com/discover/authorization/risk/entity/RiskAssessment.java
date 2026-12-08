package com.discover.authorization.risk.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

@Entity
@Table(name = "risk_assessments",
       indexes = {
           @Index(name = "idx_risk_card_created", columnList = "card_id, assessed_at"),
           @Index(name = "idx_risk_reference", columnList = "transaction_reference")
       })
public class RiskAssessment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "risk_assessment_id")
    private Long riskAssessmentId;

    @Column(name = "transaction_reference", nullable = false, length = 100)
    private String transactionReference;

    @Column(name = "card_id")
    private Long cardId;

    @Column(name = "merchant_id", nullable = false, length = 50)
    private String merchantId;

    @Column(name = "merchant_category_code", nullable = false, length = 4)
    private String merchantCategoryCode;

    @Column(name = "transaction_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal transactionAmount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode;

    @Column(name = "risk_score", nullable = false)
    private int riskScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 10)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_decision", nullable = false, length = 10)
    private RiskDecision riskDecision;

    @Column(name = "risk_factors", nullable = false, columnDefinition = "TEXT")
    private String riskFactors;

    @Column(name = "assessed_at", nullable = false)
    private LocalDateTime assessedAt;

    public RiskAssessment() {
    }

    @PrePersist
    protected void onCreate() {
        if (assessedAt == null) assessedAt = LocalDateTime.now();
    }

    public Long getRiskAssessmentId() { return riskAssessmentId; }
    public void setRiskAssessmentId(Long value) { this.riskAssessmentId = value; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String value) { this.transactionReference = value; }
    public Long getCardId() { return cardId; }
    public void setCardId(Long value) { this.cardId = value; }
    public String getMerchantId() { return merchantId; }
    public void setMerchantId(String value) { this.merchantId = value; }
    public String getMerchantCategoryCode() { return merchantCategoryCode; }
    public void setMerchantCategoryCode(String value) { this.merchantCategoryCode = value; }
    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public void setTransactionAmount(BigDecimal value) { this.transactionAmount = value; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String value) { this.currencyCode = value; }
    public int getRiskScore() { return riskScore; }
    public void setRiskScore(int value) { this.riskScore = value; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel value) { this.riskLevel = value; }
    public RiskDecision getRiskDecision() { return riskDecision; }
    public void setRiskDecision(RiskDecision value) { this.riskDecision = value; }
    public String getRiskFactors() { return riskFactors; }
    public void setRiskFactors(String value) { this.riskFactors = value; }
    public LocalDateTime getAssessedAt() { return assessedAt; }
    public void setAssessedAt(LocalDateTime value) { this.assessedAt = value; }
}
