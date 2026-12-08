package com.discover.authorization.repository;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.discover.authorization.entity.PaymentRefund;

public interface PaymentRefundRepository extends JpaRepository<PaymentRefund, Long> {
    boolean existsByRefundReference(String refundReference);
    List<PaymentRefund> findByAuthorizationTransactionIdOrderByCreatedAtDesc(Long authorizationTransactionId);
    @Query("select r from PaymentRefund r where r.authorizationTransactionId in (select a.authorizationTransactionId from AuthorizationTransaction a where a.merchantId=:merchantCode)")
    Page<PaymentRefund> findMerchantRefunds(@Param("merchantCode") String merchantCode, Pageable pageable);
    @Query("select count(r) from PaymentRefund r where r.authorizationTransactionId in (select a.authorizationTransactionId from AuthorizationTransaction a where a.merchantId=:merchantCode)")
    long countMerchantRefunds(@Param("merchantCode") String merchantCode);
    @Query("select coalesce(sum(r.refundAmount),0) from PaymentRefund r where r.authorizationTransactionId in (select a.authorizationTransactionId from AuthorizationTransaction a where a.merchantId=:merchantCode) and r.refundStatus='COMPLETED'")
    BigDecimal sumMerchantRefunds(@Param("merchantCode") String merchantCode);
    @Query("SELECT COALESCE(SUM(r.refundAmount), 0) FROM PaymentRefund r WHERE r.authorizationTransactionId = :authorizationTransactionId AND r.refundStatus = 'COMPLETED'")
    BigDecimal sumCompletedRefunds(@Param("authorizationTransactionId") Long authorizationTransactionId);
}
