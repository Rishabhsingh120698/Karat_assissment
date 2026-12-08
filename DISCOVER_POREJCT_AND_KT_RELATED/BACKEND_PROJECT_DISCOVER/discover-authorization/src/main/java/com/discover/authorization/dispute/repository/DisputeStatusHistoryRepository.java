package com.discover.authorization.dispute.repository;
import java.util.List; import org.springframework.data.jpa.repository.JpaRepository; import com.discover.authorization.dispute.entity.DisputeStatusHistory;
public interface DisputeStatusHistoryRepository extends JpaRepository<DisputeStatusHistory,Long>{ List<DisputeStatusHistory> findByDisputeIdOrderByChangedAtAsc(Long id); }
