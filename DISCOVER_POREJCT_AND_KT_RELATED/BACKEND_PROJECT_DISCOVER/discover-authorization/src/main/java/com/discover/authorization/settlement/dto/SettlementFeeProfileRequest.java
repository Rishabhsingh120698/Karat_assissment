package com.discover.authorization.settlement.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SettlementFeeProfileRequest(
        @NotBlank(message = "Merchant code is required")
        @Size(max = 40, message = "Merchant code cannot exceed 40 characters")
        String merchantCode,

        @NotNull(message = "Acquirer fee rate is required")
        @DecimalMin(value = "0.0000", message = "Acquirer fee rate cannot be negative")
        @DecimalMax(value = "100.0000", message = "Acquirer fee rate cannot exceed 100 percent")
        BigDecimal acquirerFeeRate,

        @NotNull(message = "Network fee rate is required")
        @DecimalMin(value = "0.0000", message = "Network fee rate cannot be negative")
        @DecimalMax(value = "100.0000", message = "Network fee rate cannot exceed 100 percent")
        BigDecimal networkFeeRate,

        @NotNull(message = "Tax rate is required")
        @DecimalMin(value = "0.0000", message = "Tax rate cannot be negative")
        @DecimalMax(value = "100.0000", message = "Tax rate cannot exceed 100 percent")
        BigDecimal taxRate,

        @Pattern(regexp = "ACTIVE|INACTIVE", message = "Status must be ACTIVE or INACTIVE")
        String status) { }
