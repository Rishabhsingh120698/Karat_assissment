package com.discover.authorization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PaymentReversalRequest {
    @NotBlank(message = "Reversal reference is required")
    @Size(max = 100, message = "Reversal reference must not exceed 100 characters")
    private String reversalReference;

    @NotBlank(message = "Reversal reason is required")
    @Size(max = 250, message = "Reversal reason must not exceed 250 characters")
    private String reversalReason;

    public PaymentReversalRequest() {}
    public String getReversalReference() { return reversalReference; }
    public void setReversalReference(String value) { this.reversalReference = value; }
    public String getReversalReason() { return reversalReason; }
    public void setReversalReason(String value) { this.reversalReason = value; }
}
