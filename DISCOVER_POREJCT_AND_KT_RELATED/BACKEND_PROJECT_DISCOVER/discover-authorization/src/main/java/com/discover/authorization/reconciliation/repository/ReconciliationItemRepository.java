package com.discover.authorization.reconciliation.repository;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.reconciliation.entity.ReconciliationItem;
public interface ReconciliationItemRepository extends JpaRepository<ReconciliationItem,Long> {
    List<ReconciliationItem> findByReconciliationRunIdOrderByReconciliationItemIdAsc(Long reconciliationRunId);
}
