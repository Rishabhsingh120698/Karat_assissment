package com.discover.authorization.reconciliation.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.reconciliation.entity.ReconciliationRun;
public interface ReconciliationRunRepository extends JpaRepository<ReconciliationRun,Long> {
    List<ReconciliationRun> findAllByOrderByCreatedAtDesc();
    List<ReconciliationRun> findBySettlementBatchIdOrderByCreatedAtDesc(Long settlementBatchId);
}
