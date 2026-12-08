package com.discover.authorization.settlement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.discover.authorization.settlement.entity.SettlementRecord;

public interface SettlementRecordRepository extends JpaRepository<SettlementRecord, Long> {
    List<SettlementRecord> findBySettlementBatchIdOrderBySettlementRecordIdAsc(Long settlementBatchId);
}
