package com.discover.authorization.settlement.dto;

import java.math.BigDecimal;

public record SettlementEligibilityResponse(
        Long clearingBatchId,
        String merchantCode,
        String currencyCode,
        long eligibleRecordCount,
        BigDecimal grossAmount,
        String message) { }
