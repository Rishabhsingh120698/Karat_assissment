package com.discover.authorization.clearing.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.discover.authorization.clearing.entity.ClearingRecord;

public interface ClearingRecordRepository extends JpaRepository<ClearingRecord, Long> {
    boolean existsByCaptureLedgerEntryId(Long captureLedgerEntryId);
    List<ClearingRecord> findByCaptureLedgerEntryIdIn(Collection<Long> captureLedgerEntryIds);
    List<ClearingRecord> findByClearingBatchIdOrderByClearingRecordIdAsc(Long clearingBatchId);
    Optional<ClearingRecord> findByClearingRecordReference(String clearingRecordReference);
}
