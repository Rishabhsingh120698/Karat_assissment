package com.discover.authorization.settlement.repository;
import java.util.List; import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository; import org.springframework.data.jpa.repository.Query; import org.springframework.data.repository.query.Param;
import com.discover.authorization.settlement.entity.SettlementBatch;
public interface SettlementBatchRepository extends JpaRepository<SettlementBatch, Long> {
 boolean existsBySettlementReference(String settlementReference);
 boolean existsByClearingBatchIdAndMerchantCode(Long clearingBatchId, String merchantCode);
 List<SettlementBatch> findAllByOrderByCreatedAtDesc();
 List<SettlementBatch> findByMerchantCodeOrderByCreatedAtDesc(String merchantCode);
 long countByMerchantCode(String merchantCode);
 @Query("select coalesce(sum(s.grossAmount),0) from SettlementBatch s where s.merchantCode=:merchantCode") java.math.BigDecimal sumGrossByMerchantCode(@Param("merchantCode") String merchantCode);
 @Query("select coalesce(sum(s.netSettlementAmount),0) from SettlementBatch s where s.merchantCode=:merchantCode") java.math.BigDecimal sumNetByMerchantCode(@Param("merchantCode") String merchantCode);
 @Query(value = "SELECT * FROM settlement_batches WHERE settlement_batch_id = :batchId FOR UPDATE", nativeQuery = true)
 Optional<SettlementBatch> findByIdForUpdate(@Param("batchId") Long batchId);
}
