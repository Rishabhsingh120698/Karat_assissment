package com.discover.authorization.settlement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SettlementBatchResponse(
        Long settlementBatchId,
        String settlementReference,
        Long clearingBatchId,
        String merchantCode,
        String currencyCode,
        Integer recordCount,
        BigDecimal grossAmount,
        BigDecimal acquirerFeeAmount,
        BigDecimal networkFeeAmount,
        BigDecimal taxAmount,
        BigDecimal netSettlementAmount,
        String settlementStatus,
        LocalDateTime createdAt,
        LocalDateTime settledAt) { }
