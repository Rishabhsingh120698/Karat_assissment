
package com.discover.authorization.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.discover.authorization.entity.LedgerEntry;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {

    List<LedgerEntry> findByAccountIdOrderByCreatedAtDesc(Long accountId);

    Optional<LedgerEntry> findByAccountIdAndLedgerEntryId(
            Long accountId,
            Long ledgerEntryId);

    boolean existsBySourceTypeAndSourceId(
            String sourceType,
            Long sourceId);

    Optional<LedgerEntry> findBySourceTypeAndSourceId(
            String sourceType,
            Long sourceId);

    /*
     * Check whether a particular authorization transaction
     * has a specific ledger entry.
     *
     * Example:
     * authorizationTransactionId = 21
     * sourceType = CAPTURE
     * entryType = DEBIT
     */
    boolean existsByAuthorizationTransactionIdAndSourceTypeAndEntryType(
            Long authorizationTransactionId,
            String sourceType,
            String entryType);

    @Query("""
            SELECT COALESCE(SUM(e.amount), 0)
            FROM LedgerEntry e
            WHERE e.accountId = :accountId
              AND e.entryType = :entryType
            """)
    BigDecimal sumAmountByAccountAndEntryType(
            @Param("accountId") Long accountId,
            @Param("entryType") String entryType);

    long countByAccountId(Long accountId);

    Page<LedgerEntry> findByAccountIdAndCreatedAtBetween(
            Long accountId,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable);
}
