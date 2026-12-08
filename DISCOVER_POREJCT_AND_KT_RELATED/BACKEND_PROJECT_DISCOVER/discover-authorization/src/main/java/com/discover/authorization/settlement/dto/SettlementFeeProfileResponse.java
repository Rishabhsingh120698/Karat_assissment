package com.discover.authorization.settlement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SettlementFeeProfileResponse(
        Long settlementFeeProfileId,
        String merchantCode,
        BigDecimal acquirerFeeRate,
        BigDecimal networkFeeRate,
        BigDecimal taxRate,
        String status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt) { }
