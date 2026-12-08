package com.discover.authorization.pos.receipt.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PosReceiptResponse {
    private String receiptType;
    private Long posPaymentId;
    private String transactionReference;
    private String merchantCode;
    private String terminalCode;
    private BigDecimal originalAmount;
    private BigDecimal receiptAmount;
    private String currencyCode;
    private String paymentStatus;
    private Long authorizationTransactionId;
    private String authorizationId;
    private LocalDateTime transactionDate;
    private Long refundId;
    private String refundReference;
    private String refundStatus;
    private String refundReason;
    private LocalDateTime refundDate;
    private String reprintNotice;

    public String getReceiptType() { return receiptType; }
    public void setReceiptType(String v) { receiptType = v; }
    public Long getPosPaymentId() { return posPaymentId; }
    public void setPosPaymentId(Long v) { posPaymentId = v; }
    public String getTransactionReference() { return transactionReference; }
    public void setTransactionReference(String v) { transactionReference = v; }
    public String getMerchantCode() { return merchantCode; }
    public void setMerchantCode(String v) { merchantCode = v; }
    public String getTerminalCode() { return terminalCode; }
    public void setTerminalCode(String v) { terminalCode = v; }
    public BigDecimal getOriginalAmount() { return originalAmount; }
    public void setOriginalAmount(BigDecimal v) { originalAmount = v; }
    public BigDecimal getReceiptAmount() { return receiptAmount; }
    public void setReceiptAmount(BigDecimal v) { receiptAmount = v; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String v) { currencyCode = v; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String v) { paymentStatus = v; }
    public Long getAuthorizationTransactionId() { return authorizationTransactionId; }
    public void setAuthorizationTransactionId(Long v) { authorizationTransactionId = v; }
    public String getAuthorizationId() { return authorizationId; }
    public void setAuthorizationId(String v) { authorizationId = v; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime v) { transactionDate = v; }
    public Long getRefundId() { return refundId; }
    public void setRefundId(Long v) { refundId = v; }
    public String getRefundReference() { return refundReference; }
    public void setRefundReference(String v) { refundReference = v; }
    public String getRefundStatus() { return refundStatus; }
    public void setRefundStatus(String v) { refundStatus = v; }
    public String getRefundReason() { return refundReason; }
    public void setRefundReason(String v) { refundReason = v; }
    public LocalDateTime getRefundDate() { return refundDate; }
    public void setRefundDate(LocalDateTime v) { refundDate = v; }
    public String getReprintNotice() { return reprintNotice; }
    public void setReprintNotice(String v) { reprintNotice = v; }
}
