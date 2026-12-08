package com.discover.authorization.risk.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.discover.authorization.risk.entity.RiskAssessment;

public class RiskAssessmentResponse {

    private Long riskAssessmentId;
    private String transactionReference;
    private Long cardId;
    private String merchantId;
    private String merchantCategoryCode;
    private BigDecimal transactionAmount;
    private String currencyCode;
    private int riskScore;
    private String riskLevel;
    private String riskDecision;
    private List<String> riskFactors;
    private LocalDateTime assessedAt;

    public RiskAssessmentResponse(RiskAssessment entity) {
        this.riskAssessmentId = entity.getRiskAssessmentId();
        this.transactionReference = entity.getTransactionReference();
        this.cardId = entity.getCardId();
        this.merchantId = entity.getMerchantId();
        this.merchantCategoryCode = entity.getMerchantCategoryCode();
        this.transactionAmount = entity.getTransactionAmount();
        this.currencyCode = entity.getCurrencyCode();
        this.riskScore = entity.getRiskScore();
        this.riskLevel = entity.getRiskLevel().name();
        this.riskDecision = entity.getRiskDecision().name();
        this.riskFactors = entity.getRiskFactors() == null || entity.getRiskFactors().isBlank()
                ? List.of() : List.of(entity.getRiskFactors().split("\\|"));
        this.assessedAt = entity.getAssessedAt();
    }

    public Long getRiskAssessmentId() { return riskAssessmentId; }
    public String getTransactionReference() { return transactionReference; }
    public Long getCardId() { return cardId; }
    public String getMerchantId() { return merchantId; }
    public String getMerchantCategoryCode() { return merchantCategoryCode; }
    public BigDecimal getTransactionAmount() { return transactionAmount; }
    public String getCurrencyCode() { return currencyCode; }
    public int getRiskScore() { return riskScore; }
    public String getRiskLevel() { return riskLevel; }
    public String getRiskDecision() { return riskDecision; }
    public List<String> getRiskFactors() { return riskFactors; }
    public LocalDateTime getAssessedAt() { return assessedAt; }
}
