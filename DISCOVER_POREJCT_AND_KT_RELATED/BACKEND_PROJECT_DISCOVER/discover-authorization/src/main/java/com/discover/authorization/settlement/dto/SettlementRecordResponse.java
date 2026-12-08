package com.discover.authorization.settlement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SettlementRecordResponse(
        Long settlementRecordId,
        Long settlementBatchId,
        Long clearingRecordId,
        String settlementRecordReference,
        BigDecimal grossAmount,
        BigDecimal acquirerFeeAmount,
        BigDecimal networkFeeAmount,
        BigDecimal taxAmount,
        BigDecimal netSettlementAmount,
        String recordStatus,
        LocalDateTime createdAt) { }
