package com.discover.authorization.clearing.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class ClearingBatchRequest {

    @NotBlank(message = "Batch reference is required")
    @Size(max = 80, message = "Batch reference cannot exceed 80 characters")
    private String batchReference;

    @NotBlank(message = "Currency code is required")
    @Pattern(regexp = "[A-Za-z]{3}", message = "Currency code must contain exactly three letters")
    private String currencyCode;

    private LocalDate clearingDate;

    public ClearingBatchRequest() { }
    public String getBatchReference() { return batchReference; }
    public void setBatchReference(String batchReference) { this.batchReference = batchReference; }
    public String getCurrencyCode() { return currencyCode; }
    public void setCurrencyCode(String currencyCode) { this.currencyCode = currencyCode; }
    public LocalDate getClearingDate() { return clearingDate; }
    public void setClearingDate(LocalDate clearingDate) { this.clearingDate = clearingDate; }
}
