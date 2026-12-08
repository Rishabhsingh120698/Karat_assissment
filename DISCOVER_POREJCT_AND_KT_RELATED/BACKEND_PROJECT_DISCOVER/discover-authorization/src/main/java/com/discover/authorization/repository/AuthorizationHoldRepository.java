
package com.discover.authorization.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.discover.authorization.entity.AuthorizationHold;

public interface AuthorizationHoldRepository
        extends JpaRepository<AuthorizationHold, Long> {

    Optional<AuthorizationHold> findByAuthorizationTransactionId(
            Long authorizationTransactionId);

    List<AuthorizationHold> findByAccountIdOrderByCreatedAtDesc(
            Long accountId);

    List<AuthorizationHold> findByAccountIdAndHoldStatusOrderByCreatedAtDesc(
            Long accountId,
            String holdStatus);

    /*
     * Find an authorization hold by its primary key
     * and acquire a database write lock.
     *
     * Native SQL is used because MariaDB 10.4 does not
     * support Hibernate's generated FOR UPDATE OF alias syntax.
     */
    @Query(value = """
            SELECT *
            FROM authorization_holds
            WHERE hold_id = :holdId
            FOR UPDATE
            """, nativeQuery = true)
    Optional<AuthorizationHold> findByIdForUpdate(
            @Param("holdId") Long holdId);

    /*
     * Find a hold using its authorization transaction ID
     * and acquire a database write lock.
     *
     * This also uses native SQL to avoid the same
     * MariaDB locking syntax incompatibility.
     */
    @Query(value = """
            SELECT *
            FROM authorization_holds
            WHERE authorization_transaction_id = :authorizationTransactionId
            FOR UPDATE
            """, nativeQuery = true)
    Optional<AuthorizationHold> findByAuthorizationTransactionIdForUpdate(
            @Param("authorizationTransactionId") Long authorizationTransactionId);

    /*
     * Calculate the total amount of active, unexpired holds
     * for an account.
     */
    @Query("""
            SELECT COALESCE(SUM(h.holdAmount), 0)
            FROM AuthorizationHold h
            WHERE h.accountId = :accountId
              AND h.holdStatus = 'ACTIVE'
              AND (h.expiresAt IS NULL OR h.expiresAt > :now)
            """)
    BigDecimal getTotalActiveHolds(
            @Param("accountId") Long accountId,
            @Param("now") LocalDateTime now);

    boolean existsByAuthorizationTransactionId(
            Long authorizationTransactionId);

    /*
     * Expire active holds whose expiry time has passed.
     */
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE AuthorizationHold h
            SET h.holdStatus = 'EXPIRED'
            WHERE h.accountId = :accountId
              AND h.holdStatus = 'ACTIVE'
              AND h.expiresAt IS NOT NULL
              AND h.expiresAt <= :now
            """)
    int expireHoldsForAccount(
            @Param("accountId") Long accountId,
            @Param("now") LocalDateTime now);
}
