
package com.discover.authorization.clearing.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.discover.authorization.entity.LedgerEntry;

public interface ClearingLedgerRepository
        extends JpaRepository<LedgerEntry, Long> {

    @Query(value = """
        SELECT *
        FROM account_ledger_entries
        WHERE source_type = 'CAPTURE'
          AND entry_type = 'DEBIT'
        ORDER BY created_at ASC, ledger_entry_id ASC
        FOR UPDATE
        """, nativeQuery = true)
    List<LedgerEntry> findCapturedDebitEntriesForUpdate();

    @Query("""
        SELECT l FROM LedgerEntry l
        WHERE l.sourceType = 'CAPTURE'
          AND l.entryType = 'DEBIT'
        ORDER BY l.createdAt ASC, l.ledgerEntryId ASC
        """)
    List<LedgerEntry> findCapturedDebitEntries();
}
