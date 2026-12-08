package com.discover.authorization.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class PaymentRefundRequest {
    @NotBlank(message = "Refund reference is required")
    @Size(max = 100, message = "Refund reference cannot exceed 100 characters")
    private String refundReference;

    @NotNull(message = "Refund amount is required")
    @DecimalMin(value = "0.01", message = "Refund amount must be greater than zero")
    private BigDecimal refundAmount;

    @NotBlank(message = "Refund reason is required")
    @Size(max = 250, message = "Refund reason cannot exceed 250 characters")
    private String refundReason;

    public PaymentRefundRequest() { }
    public String getRefundReference() { return refundReference; }
    public void setRefundReference(String value) { this.refundReference = value; }
    public BigDecimal getRefundAmount() { return refundAmount; }
    public void setRefundAmount(BigDecimal value) { this.refundAmount = value; }
    public String getRefundReason() { return refundReason; }
    public void setRefundReason(String value) { this.refundReason = value; }
}
