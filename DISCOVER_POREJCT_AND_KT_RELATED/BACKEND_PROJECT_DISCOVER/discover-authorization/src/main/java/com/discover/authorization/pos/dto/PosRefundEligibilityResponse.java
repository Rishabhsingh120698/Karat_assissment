package com.discover.authorization.pos.dto;

import java.math.BigDecimal;

public class PosRefundEligibilityResponse {
    private Long posPaymentId;
    private Long authorizationTransactionId;
    private String transactionReference;
    private String paymentStatus;
    private BigDecimal capturedAmount;
    private BigDecimal alreadyRefundedAmount;
    private BigDecimal remainingRefundableAmount;
    private boolean eligible;
    private String message;

    public PosRefundEligibilityResponse(Long posPaymentId, Long authorizationTransactionId,
            String transactionReference, String paymentStatus, BigDecimal capturedAmount,
            BigDecimal alreadyRefundedAmount, BigDecimal remainingRefundableAmount,
            boolean eligible, String message) {
        this.posPaymentId = posPaymentId;
        this.authorizationTransactionId = authorizationTransactionId;
        this.transactionReference = transactionReference;
        this.paymentStatus = paymentStatus;
        this.capturedAmount = capturedAmount;
        this.alreadyRefundedAmount = alreadyRefundedAmount;
        this.remainingRefundableAmount = remainingRefundableAmount;
        this.eligible = eligible;
        this.message = message;
    }
    public Long getPosPaymentId() { return posPaymentId; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public String getTransactionReference() { return transactionReference; }
    public String getPaymentStatus() { return paymentStatus; }
    public BigDecimal getCapturedAmount() { return capturedAmount; }
    public BigDecimal getAlreadyRefundedAmount() { return alreadyRefundedAmount; }
    public BigDecimal getRemainingRefundableAmount() { return remainingRefundableAmount; }
    public boolean isEligible() { return eligible; }
    public String getMessage() { return message; }
}
