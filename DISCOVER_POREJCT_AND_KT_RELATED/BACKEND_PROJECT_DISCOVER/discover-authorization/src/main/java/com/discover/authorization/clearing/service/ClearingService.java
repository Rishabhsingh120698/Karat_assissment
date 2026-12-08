package com.discover.authorization.clearing.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.clearing.dto.ClearingBatchRequest;
import com.discover.authorization.clearing.dto.ClearingBatchResponse;
import com.discover.authorization.clearing.dto.ClearingEligibilityResponse;
import com.discover.authorization.clearing.dto.ClearingRecordResponse;
import com.discover.authorization.clearing.entity.ClearingBatch;
import com.discover.authorization.clearing.entity.ClearingRecord;
import com.discover.authorization.clearing.repository.ClearingBatchRepository;
import com.discover.authorization.clearing.repository.ClearingLedgerRepository;
import com.discover.authorization.clearing.repository.ClearingRecordRepository;
import com.discover.authorization.entity.AuthorizationHold;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.LedgerEntry;
import com.discover.authorization.repository.AuthorizationHoldRepository;
import com.discover.authorization.repository.AuthorizationRepository;

@Service
public class ClearingService {

    private final ClearingBatchRepository batchRepository;
    private final ClearingRecordRepository recordRepository;
    private final ClearingLedgerRepository ledgerRepository;
    private final AuthorizationRepository authorizationRepository;
    private final AuthorizationHoldRepository holdRepository;

    public ClearingService(ClearingBatchRepository batchRepository,
            ClearingRecordRepository recordRepository,
            ClearingLedgerRepository ledgerRepository,
            AuthorizationRepository authorizationRepository,
            AuthorizationHoldRepository holdRepository) {
        this.batchRepository = batchRepository;
        this.recordRepository = recordRepository;
        this.ledgerRepository = ledgerRepository;
        this.authorizationRepository = authorizationRepository;
        this.holdRepository = holdRepository;
    }

    /**
     * Creates one currency-specific clearing batch from captured payment ledger debits.
     * The source capture ledger rows are locked during batch generation. A unique database
     * constraint on capture_ledger_entry_id provides a second line of duplicate protection.
     */
    @Transactional
    public ClearingBatchResponse generateBatch(ClearingBatchRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Clearing batch request is required");
        }

        String batchReference = requiredText(request.getBatchReference(), "Batch reference");
        String currencyCode = requiredText(request.getCurrencyCode(), "Currency code")
                .toUpperCase(Locale.ROOT);
        if (!currencyCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency code must contain exactly three letters");
        }
        if (batchRepository.existsByBatchReference(batchReference)) {
            throw new IllegalArgumentException("Duplicate clearing batch reference: " + batchReference);
        }

        List<LedgerEntry> captureEntries = ledgerRepository.findCapturedDebitEntriesForUpdate();
        if (captureEntries.isEmpty()) {
            throw new IllegalArgumentException("No captured payment ledger entries are available for clearing");
        }

        List<Long> candidateIds = captureEntries.stream()
                .filter(entry -> currencyCode.equalsIgnoreCase(entry.getCurrencyCode()))
                .map(LedgerEntry::getLedgerEntryId)
                .toList();
        if (candidateIds.isEmpty()) {
            throw new IllegalArgumentException("No captured payment entries found for currency " + currencyCode);
        }

        Set<Long> alreadyClearedIds = new HashSet<>();
        recordRepository.findByCaptureLedgerEntryIdIn(candidateIds)
                .forEach(record -> alreadyClearedIds.add(record.getCaptureLedgerEntryId()));

        List<LedgerEntry> eligibleEntries = new ArrayList<>();
        for (LedgerEntry entry : captureEntries) {
            if (currencyCode.equalsIgnoreCase(entry.getCurrencyCode())
                    && !alreadyClearedIds.contains(entry.getLedgerEntryId())) {
                validateCaptureSource(entry);
                eligibleEntries.add(entry);
            }
        }

        if (eligibleEntries.isEmpty()) {
            throw new IllegalArgumentException(
                    "No uncleared captured payment entries are available for currency " + currencyCode);
        }

        ClearingBatch batch = new ClearingBatch();
        batch.setBatchReference(batchReference);
        batch.setClearingDate(request.getClearingDate() == null
                ? LocalDate.now() : request.getClearingDate());
        batch.setCurrencyCode(currencyCode);
        batch.setRecordCount(0);
        batch.setTotalAmount(BigDecimal.ZERO);
        batch.setBatchStatus("GENERATED");
        ClearingBatch savedBatch = batchRepository.saveAndFlush(batch);

        BigDecimal total = BigDecimal.ZERO;
        List<ClearingRecord> records = new ArrayList<>();
        for (LedgerEntry entry : eligibleEntries) {
            AuthorizationTransaction authorization = authorizationRepository
                    .findById(entry.getAuthorizationTransactionId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Authorization transaction missing for capture ledger entry "
                                    + entry.getLedgerEntryId()));
            AuthorizationHold hold = holdRepository.findById(entry.getHoldId())
                    .orElseThrow(() -> new IllegalStateException(
                            "Authorization hold missing for capture ledger entry "
                                    + entry.getLedgerEntryId()));

            validateAuthorizationAndHold(entry, authorization, hold);

            ClearingRecord record = new ClearingRecord();
            record.setClearingBatchId(savedBatch.getClearingBatchId());
            record.setCaptureLedgerEntryId(entry.getLedgerEntryId());
            record.setAuthorizationTransactionId(authorization.getAuthorizationTransactionId());
            record.setHoldId(hold.getHoldId());
            record.setMerchantId(authorization.getMerchantId());
            record.setClearingRecordReference("CLR-" + savedBatch.getClearingBatchId()
                    + "-" + entry.getLedgerEntryId());
            record.setAmount(entry.getAmount());
            record.setCurrencyCode(entry.getCurrencyCode());
            record.setCaptureReference(entry.getEntryReference());
            record.setRecordStatus("READY_FOR_SETTLEMENT");
            record.setCapturedAt(entry.getCreatedAt());
            records.add(record);
            total = total.add(entry.getAmount());
        }

        recordRepository.saveAllAndFlush(records);
        savedBatch.setRecordCount(records.size());
        savedBatch.setTotalAmount(total);
        return toBatchResponse(batchRepository.save(savedBatch));
    }

    @Transactional(readOnly = true)
    public ClearingEligibilityResponse getEligibility(String requestedCurrencyCode) {
        String currencyCode = requiredText(requestedCurrencyCode, "Currency code")
                .toUpperCase(Locale.ROOT);
        if (!currencyCode.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Currency code must contain exactly three letters");
        }
        List<LedgerEntry> captures = ledgerRepository.findCapturedDebitEntries();
        List<Long> ids = captures.stream()
                .filter(entry -> currencyCode.equalsIgnoreCase(entry.getCurrencyCode()))
                .map(LedgerEntry::getLedgerEntryId).toList();
        if (ids.isEmpty()) {
            return new ClearingEligibilityResponse(currencyCode, 0, BigDecimal.ZERO);
        }
        Set<Long> cleared = new HashSet<>();
        recordRepository.findByCaptureLedgerEntryIdIn(ids)
                .forEach(record -> cleared.add(record.getCaptureLedgerEntryId()));
        long count = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (LedgerEntry entry : captures) {
            if (currencyCode.equalsIgnoreCase(entry.getCurrencyCode())
                    && !cleared.contains(entry.getLedgerEntryId())) {
                count++;
                total = total.add(entry.getAmount());
            }
        }
        return new ClearingEligibilityResponse(currencyCode, count, total);
    }

    @Transactional(readOnly = true)
    public List<ClearingBatchResponse> getAllBatches() {
        return batchRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toBatchResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClearingBatchResponse getBatch(Long batchId) {
        return toBatchResponse(findBatch(batchId));
    }

    @Transactional(readOnly = true)
    public List<ClearingRecordResponse> getRecordsForBatch(Long batchId) {
        findBatch(batchId);
        return recordRepository.findByClearingBatchIdOrderByClearingRecordIdAsc(batchId)
                .stream().map(this::toRecordResponse).toList();
    }

    @Transactional(readOnly = true)
    public ClearingRecordResponse getRecord(Long recordId) {
        if (recordId == null || recordId <= 0) {
            throw new IllegalArgumentException("Clearing record ID must be positive");
        }
        ClearingRecord record = recordRepository.findById(recordId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Clearing record not found: " + recordId));
        return toRecordResponse(record);
    }

    private void validateCaptureSource(LedgerEntry entry) {
        if (entry.getAuthorizationTransactionId() == null || entry.getHoldId() == null
                || entry.getSourceId() == null || !entry.getSourceId().equals(entry.getHoldId())
                || entry.getAmount() == null || entry.getAmount().signum() <= 0
                || entry.getCreatedAt() == null || entry.getEntryReference() == null) {
            throw new IllegalStateException(
                    "Capture ledger entry is incomplete or inconsistent: " + entry.getLedgerEntryId());
        }
    }

    private void validateAuthorizationAndHold(LedgerEntry entry,
            AuthorizationTransaction authorization, AuthorizationHold hold) {
        if (!"APPROVED".equals(authorization.getAuthorizationStatus())) {
            throw new IllegalStateException("Capture references a non-approved authorization: "
                    + authorization.getAuthorizationTransactionId());
        }
        if (!"CAPTURED".equals(hold.getHoldStatus())) {
            throw new IllegalStateException("Capture references a hold that is not CAPTURED: "
                    + hold.getHoldId());
        }
        if (authorization.getAccountId() == null || authorization.getTransactionAmount() == null
                || authorization.getCurrencyCode() == null || hold.getHoldAmount() == null
                || !authorization.getAuthorizationTransactionId().equals(entry.getAuthorizationTransactionId())
                || !authorization.getAuthorizationTransactionId().equals(hold.getAuthorizationTransactionId())
                || !authorization.getAccountId().equals(entry.getAccountId())
                || authorization.getTransactionAmount().compareTo(entry.getAmount()) != 0
                || hold.getHoldAmount().compareTo(entry.getAmount()) != 0
                || !authorization.getCurrencyCode().equalsIgnoreCase(entry.getCurrencyCode())
                || authorization.getMerchantId() == null || authorization.getMerchantId().isBlank()) {
            throw new IllegalStateException("Capture ledger entry does not match its authorization and hold: "
                    + entry.getLedgerEntryId());
        }
    }

    private ClearingBatch findBatch(Long batchId) {
        if (batchId == null || batchId <= 0) {
            throw new IllegalArgumentException("Clearing batch ID must be positive");
        }
        return batchRepository.findById(batchId)
                .orElseThrow(() -> new IllegalArgumentException("Clearing batch not found: " + batchId));
    }

    private String requiredText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim();
    }

    private ClearingBatchResponse toBatchResponse(ClearingBatch batch) {
        return new ClearingBatchResponse(batch.getClearingBatchId(), batch.getBatchReference(),
                batch.getClearingDate(), batch.getCurrencyCode(), batch.getRecordCount(),
                batch.getTotalAmount(), batch.getBatchStatus(), batch.getCreatedAt());
    }

    private ClearingRecordResponse toRecordResponse(ClearingRecord record) {
        return new ClearingRecordResponse(record.getClearingRecordId(), record.getClearingBatchId(),
                record.getCaptureLedgerEntryId(), record.getAuthorizationTransactionId(),
                record.getHoldId(), record.getMerchantId(), record.getClearingRecordReference(),
                record.getAmount(), record.getCurrencyCode(), record.getCaptureReference(),
                record.getRecordStatus(), record.getCapturedAt(), record.getCreatedAt());
    }
}
