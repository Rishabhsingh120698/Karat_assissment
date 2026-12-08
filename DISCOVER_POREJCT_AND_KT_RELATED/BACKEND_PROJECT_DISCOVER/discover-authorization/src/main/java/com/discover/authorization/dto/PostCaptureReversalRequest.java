package com.discover.authorization.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PostCaptureReversalRequest {
    @NotBlank(message = "Reversal reference is required")
    @Size(max = 100, message = "Reversal reference cannot exceed 100 characters")
    private String reversalReference;
    @NotBlank(message = "Reversal reason is required")
    @Size(max = 250, message = "Reversal reason cannot exceed 250 characters")
    private String reversalReason;
    public PostCaptureReversalRequest() { }
    public String getReversalReference() { return reversalReference; }
    public void setReversalReference(String v) { reversalReference = v; }
    public String getReversalReason() { return reversalReason; }
    public void setReversalReason(String v) { reversalReason = v; }
}
