package com.discover.authorization.clearing.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.clearing.entity.ClearingBatch;

public interface ClearingBatchRepository extends JpaRepository<ClearingBatch, Long> {
    boolean existsByBatchReference(String batchReference);
    List<ClearingBatch> findAllByOrderByCreatedAtDesc();
}
