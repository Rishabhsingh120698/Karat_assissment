package com.discover.authorization.settlement.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.discover.authorization.clearing.entity.ClearingRecord;

public interface SettlementClearingRecordRepository extends JpaRepository<ClearingRecord, Long> {

    List<ClearingRecord> findByClearingBatchIdAndMerchantIdAndRecordStatusOrderByClearingRecordIdAsc(
            Long clearingBatchId, String merchantId, String recordStatus);

    @Query(value = "SELECT * FROM clearing_records "
            + "WHERE clearing_batch_id = :clearingBatchId "
            + "AND merchant_id = :merchantCode "
            + "AND record_status = 'READY_FOR_SETTLEMENT' "
            + "ORDER BY clearing_record_id ASC FOR UPDATE", nativeQuery = true)
    List<ClearingRecord> findEligibleRecordsForUpdate(
            @Param("clearingBatchId") Long clearingBatchId,
            @Param("merchantCode") String merchantCode);
}
