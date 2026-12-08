package com.discover.authorization.dispute.repository;
import java.util.List; import org.springframework.data.jpa.repository.JpaRepository; import com.discover.authorization.dispute.entity.DisputeEvidence;
public interface DisputeEvidenceRepository extends JpaRepository<DisputeEvidence,Long>{ List<DisputeEvidence> findByDisputeIdOrderBySubmittedAtAsc(Long id); }
