package com.discover.authorization.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.entity.PaymentReversal;

public interface PaymentReversalRepository extends JpaRepository<PaymentReversal, Long> {
    Optional<PaymentReversal> findByAuthorizationTransactionId(Long authorizationTransactionId);
    boolean existsByAuthorizationTransactionId(Long authorizationTransactionId);
    boolean existsByReversalReference(String reversalReference);
}
