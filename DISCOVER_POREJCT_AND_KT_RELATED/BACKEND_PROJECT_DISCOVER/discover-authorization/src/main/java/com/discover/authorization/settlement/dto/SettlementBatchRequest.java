package com.discover.authorization.settlement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SettlementBatchRequest(
        @NotNull(message = "Clearing batch ID is required")
        @Positive(message = "Clearing batch ID must be positive")
        Long clearingBatchId,

        @NotBlank(message = "Merchant code is required")
        @Size(max = 40, message = "Merchant code cannot exceed 40 characters")
        String merchantCode,

        @NotBlank(message = "Settlement reference is required")
        @Size(max = 100, message = "Settlement reference cannot exceed 100 characters")
        String settlementReference) { }
