package com.discover.authorization.dispute.repository;
import java.util.Optional; import org.springframework.data.jpa.repository.JpaRepository; import com.discover.authorization.dispute.entity.DisputeCase;
public interface DisputeCaseRepository extends JpaRepository<DisputeCase,Long>{ Optional<DisputeCase> findByDisputeReference(String ref); boolean existsByAuthorizationTransactionId(Long id); }
