package com.discover.authorization.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.discover.authorization.entity.AuthorizationTransaction;

public interface AuthorizationRepository extends JpaRepository<AuthorizationTransaction, Long> {
    Optional<AuthorizationTransaction> findByTransactionReference(String transactionReference);
    boolean existsByTransactionReference(String transactionReference);
    long countByCardIdAndProcessedAtAfter(Long cardId, LocalDateTime processedAt);
    long countByCardIdAndAuthorizationStatusAndProcessedAtAfter(Long cardId, String authorizationStatus, LocalDateTime processedAt);
    Page<AuthorizationTransaction> findByAccountIdIn(List<Long> accountIds, Pageable pageable);
    Page<AuthorizationTransaction> findByMerchantId(String merchantId, Pageable pageable);
    Page<AuthorizationTransaction> findByMerchantIdAndProcessedAtBetween(String merchantId, LocalDateTime from, LocalDateTime to, Pageable pageable);
    long countByMerchantId(String merchantId);
    long countByMerchantIdAndAuthorizationStatus(String merchantId, String status);
    @Query("select coalesce(sum(a.transactionAmount),0) from AuthorizationTransaction a where a.merchantId=:merchantId")
    BigDecimal sumAmountByMerchantId(@Param("merchantId") String merchantId);
    @Query("SELECT a FROM AuthorizationTransaction a WHERE a.accountId IN :accountIds AND a.processedAt >= :fromDate AND a.processedAt <= :toDate")
    Page<AuthorizationTransaction> findCustomerHistoryBetween(@Param("accountIds") List<Long> accountIds,@Param("fromDate") LocalDateTime fromDate,@Param("toDate") LocalDateTime toDate,Pageable pageable);
    @Query("SELECT a FROM AuthorizationTransaction a WHERE a.merchantId = :merchantId AND a.processedAt >= :fromDate AND a.processedAt <= :toDate")
    Page<AuthorizationTransaction> findMerchantHistoryBetween(@Param("merchantId") String merchantId,@Param("fromDate") LocalDateTime fromDate,@Param("toDate") LocalDateTime toDate,Pageable pageable);
}
