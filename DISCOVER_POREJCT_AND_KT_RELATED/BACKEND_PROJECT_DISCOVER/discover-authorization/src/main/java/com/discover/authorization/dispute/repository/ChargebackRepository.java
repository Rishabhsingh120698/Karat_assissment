package com.discover.authorization.dispute.repository;
import java.util.Optional; import org.springframework.data.jpa.repository.JpaRepository; import com.discover.authorization.dispute.entity.Chargeback;
public interface ChargebackRepository extends JpaRepository<Chargeback,Long>{ Optional<Chargeback> findByDisputeId(Long id); }
