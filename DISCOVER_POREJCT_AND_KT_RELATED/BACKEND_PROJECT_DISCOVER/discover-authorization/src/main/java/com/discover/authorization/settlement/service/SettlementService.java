package com.discover.authorization.settlement.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.clearing.entity.ClearingBatch;
import com.discover.authorization.clearing.entity.ClearingRecord;
import com.discover.authorization.clearing.repository.ClearingBatchRepository;
import com.discover.authorization.merchant.repository.MerchantRepository;
import com.discover.authorization.settlement.dto.SettlementBatchRequest;
import com.discover.authorization.settlement.dto.SettlementBatchResponse;
import com.discover.authorization.settlement.dto.SettlementEligibilityResponse;
import com.discover.authorization.settlement.dto.SettlementFeeProfileRequest;
import com.discover.authorization.settlement.dto.SettlementFeeProfileResponse;
import com.discover.authorization.settlement.dto.SettlementRecordResponse;
import com.discover.authorization.settlement.entity.SettlementBatch;
import com.discover.authorization.settlement.entity.SettlementFeeProfile;
import com.discover.authorization.settlement.entity.SettlementRecord;
import com.discover.authorization.settlement.repository.SettlementBatchRepository;
import com.discover.authorization.settlement.repository.SettlementClearingRecordRepository;
import com.discover.authorization.settlement.repository.SettlementFeeProfileRepository;
import com.discover.authorization.settlement.repository.SettlementRecordRepository;

@Service
public class SettlementService {

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final BigDecimal ZERO = new BigDecimal("0.00");

    private final SettlementFeeProfileRepository feeProfileRepository;
    private final SettlementBatchRepository settlementBatchRepository;
    private final SettlementRecordRepository settlementRecordRepository;
    private final SettlementClearingRecordRepository clearingRecordRepository;
    private final ClearingBatchRepository clearingBatchRepository;
    private final MerchantRepository merchantRepository;

    public SettlementService(SettlementFeeProfileRepository feeProfileRepository,
            SettlementBatchRepository settlementBatchRepository,
            SettlementRecordRepository settlementRecordRepository,
            SettlementClearingRecordRepository clearingRecordRepository,
            ClearingBatchRepository clearingBatchRepository,
            MerchantRepository merchantRepository) {
        this.feeProfileRepository = feeProfileRepository;
        this.settlementBatchRepository = settlementBatchRepository;
        this.settlementRecordRepository = settlementRecordRepository;
        this.clearingRecordRepository = clearingRecordRepository;
        this.clearingBatchRepository = clearingBatchRepository;
        this.merchantRepository = merchantRepository;
    }

    @Transactional
    public SettlementFeeProfileResponse createFeeProfile(SettlementFeeProfileRequest request) {
        if (request == null) throw new IllegalArgumentException("Fee profile request is required");
        String merchantCode = requiredText(request.merchantCode(), "Merchant code").toUpperCase(Locale.ROOT);
        if (!merchantRepository.existsByMerchantCode(merchantCode)) {
            throw new IllegalArgumentException("Merchant not found: " + merchantCode);
        }
        if (feeProfileRepository.existsByMerchantCode(merchantCode)) {
            throw new IllegalArgumentException("A settlement fee profile already exists for merchant " + merchantCode);
        }
        validateRates(request.acquirerFeeRate(), request.networkFeeRate(), request.taxRate());

        SettlementFeeProfile profile = new SettlementFeeProfile();
        profile.setMerchantCode(merchantCode);
        profile.setAcquirerFeeRate(request.acquirerFeeRate());
        profile.setNetworkFeeRate(request.networkFeeRate());
        profile.setTaxRate(request.taxRate());
        profile.setStatus(request.status() == null ? "ACTIVE" : request.status());
        return toFeeProfileResponse(feeProfileRepository.save(profile));
    }

    @Transactional(readOnly = true)
    public List<SettlementFeeProfileResponse> getFeeProfiles() {
        return feeProfileRepository.findAll().stream().map(this::toFeeProfileResponse).toList();
    }

    @Transactional(readOnly = true)
    public SettlementFeeProfileResponse getFeeProfile(String requestedMerchantCode) {
        String merchantCode = requiredText(requestedMerchantCode, "Merchant code").toUpperCase(Locale.ROOT);
        SettlementFeeProfile profile = feeProfileRepository.findByMerchantCode(merchantCode)
                .orElseThrow(() -> new IllegalArgumentException("Settlement fee profile not found for merchant " + merchantCode));
        return toFeeProfileResponse(profile);
    }

    @Transactional(readOnly = true)
    public SettlementEligibilityResponse getEligibility(Long clearingBatchId, String requestedMerchantCode) {
        if (clearingBatchId == null || clearingBatchId <= 0) {
            throw new IllegalArgumentException("Clearing batch ID must be positive");
        }
        String merchantCode = requiredText(requestedMerchantCode, "Merchant code").toUpperCase(Locale.ROOT);
        ClearingBatch clearingBatch = findClearingBatch(clearingBatchId);
        List<ClearingRecord> records = clearingRecordRepository
                .findByClearingBatchIdAndMerchantIdAndRecordStatusOrderByClearingRecordIdAsc(
                        clearingBatchId, merchantCode, "READY_FOR_SETTLEMENT");
        BigDecimal gross = records.stream().map(ClearingRecord::getAmount)
                .reduce(ZERO, BigDecimal::add);
        return new SettlementEligibilityResponse(clearingBatchId, merchantCode,
                clearingBatch.getCurrencyCode(), records.size(), gross,
                records.isEmpty() ? "No records are ready for settlement" : "Records are ready for settlement");
    }

    @Transactional
    public SettlementBatchResponse generateSettlement(SettlementBatchRequest request) {
        if (request == null) throw new IllegalArgumentException("Settlement request is required");
        Long clearingBatchId = request.clearingBatchId();
        if (clearingBatchId == null || clearingBatchId <= 0) {
            throw new IllegalArgumentException("Clearing batch ID must be positive");
        }
        String merchantCode = requiredText(request.merchantCode(), "Merchant code").toUpperCase(Locale.ROOT);
        String settlementReference = requiredText(request.settlementReference(), "Settlement reference");

        ClearingBatch clearingBatch = findClearingBatch(clearingBatchId);
        if (!"GENERATED".equals(clearingBatch.getBatchStatus())) {
            throw new IllegalStateException("Clearing batch is not in GENERATED status");
        }
        if (settlementBatchRepository.existsBySettlementReference(settlementReference)) {
            throw new IllegalArgumentException("Duplicate settlement reference: " + settlementReference);
        }
        if (settlementBatchRepository.existsByClearingBatchIdAndMerchantCode(clearingBatchId, merchantCode)) {
            throw new IllegalArgumentException("A settlement already exists for this merchant and clearing batch");
        }

        SettlementFeeProfile profile = feeProfileRepository.findByMerchantCode(merchantCode)
                .orElseThrow(() -> new IllegalArgumentException("Settlement fee profile not found for merchant " + merchantCode));
        if (!"ACTIVE".equals(profile.getStatus())) {
            throw new IllegalStateException("Settlement fee profile is not ACTIVE for merchant " + merchantCode);
        }

        // Native SELECT ... FOR UPDATE is used without an alias for MariaDB compatibility.
        List<ClearingRecord> eligibleRecords = clearingRecordRepository
                .findEligibleRecordsForUpdate(clearingBatchId, merchantCode);
        if (eligibleRecords.isEmpty()) {
            throw new IllegalArgumentException("No clearing records are ready for settlement for merchant " + merchantCode);
        }

        SettlementBatch batch = new SettlementBatch();
        batch.setSettlementReference(settlementReference);
        batch.setClearingBatchId(clearingBatchId);
        batch.setMerchantCode(merchantCode);
        batch.setCurrencyCode(clearingBatch.getCurrencyCode());
        batch.setSettlementStatus("PENDING");
        SettlementBatch savedBatch = settlementBatchRepository.saveAndFlush(batch);

        BigDecimal grossTotal = ZERO;
        BigDecimal acquirerFeeTotal = ZERO;
        BigDecimal networkFeeTotal = ZERO;
        BigDecimal taxTotal = ZERO;
        BigDecimal netTotal = ZERO;
        List<SettlementRecord> settlementRecords = new ArrayList<>();

        for (ClearingRecord clearingRecord : eligibleRecords) {
            if (!clearingBatchId.equals(clearingRecord.getClearingBatchId())
                    || !merchantCode.equalsIgnoreCase(clearingRecord.getMerchantId())
                    || !clearingBatch.getCurrencyCode().equalsIgnoreCase(clearingRecord.getCurrencyCode())
                    || clearingRecord.getAmount() == null || clearingRecord.getAmount().signum() <= 0) {
                throw new IllegalStateException("Clearing record is inconsistent: " + clearingRecord.getClearingRecordId());
            }

            BigDecimal gross = clearingRecord.getAmount().setScale(2, RoundingMode.HALF_UP);
            BigDecimal acquirerFee = calculatePercentage(gross, profile.getAcquirerFeeRate());
            BigDecimal networkFee = calculatePercentage(gross, profile.getNetworkFeeRate());
            BigDecimal tax = calculatePercentage(acquirerFee.add(networkFee), profile.getTaxRate());
            BigDecimal net = gross.subtract(acquirerFee).subtract(networkFee).subtract(tax)
                    .setScale(2, RoundingMode.HALF_UP);
            if (net.signum() < 0) {
                throw new IllegalStateException("Calculated net settlement amount cannot be negative");
            }

            SettlementRecord record = new SettlementRecord();
            record.setSettlementBatchId(savedBatch.getSettlementBatchId());
            record.setClearingRecordId(clearingRecord.getClearingRecordId());
            record.setSettlementRecordReference("STL-" + savedBatch.getSettlementBatchId()
                    + "-" + clearingRecord.getClearingRecordId());
            record.setGrossAmount(gross);
            record.setAcquirerFeeAmount(acquirerFee);
            record.setNetworkFeeAmount(networkFee);
            record.setTaxAmount(tax);
            record.setNetSettlementAmount(net);
            record.setRecordStatus("PENDING");
            settlementRecords.add(record);

            clearingRecord.setRecordStatus("IN_SETTLEMENT");
            grossTotal = grossTotal.add(gross);
            acquirerFeeTotal = acquirerFeeTotal.add(acquirerFee);
            networkFeeTotal = networkFeeTotal.add(networkFee);
            taxTotal = taxTotal.add(tax);
            netTotal = netTotal.add(net);
        }

        settlementRecordRepository.saveAllAndFlush(settlementRecords);
        clearingRecordRepository.saveAll(eligibleRecords);
        savedBatch.setRecordCount(settlementRecords.size());
        savedBatch.setGrossAmount(grossTotal);
        savedBatch.setAcquirerFeeAmount(acquirerFeeTotal);
        savedBatch.setNetworkFeeAmount(networkFeeTotal);
        savedBatch.setTaxAmount(taxTotal);
        savedBatch.setNetSettlementAmount(netTotal);
        return toBatchResponse(settlementBatchRepository.save(savedBatch));
    }

    @Transactional
    public SettlementBatchResponse completeSettlement(Long settlementBatchId) {
        if (settlementBatchId == null || settlementBatchId <= 0) {
            throw new IllegalArgumentException("Settlement batch ID must be positive");
        }
        SettlementBatch batch = settlementBatchRepository.findByIdForUpdate(settlementBatchId)
                .orElseThrow(() -> new IllegalArgumentException("Settlement batch not found: " + settlementBatchId));
        if ("SETTLED".equals(batch.getSettlementStatus())) {
            return toBatchResponse(batch);
        }
        if (!"PENDING".equals(batch.getSettlementStatus())) {
            throw new IllegalStateException("Only PENDING settlement batches can be completed");
        }

        List<SettlementRecord> settlementRecords = settlementRecordRepository
                .findBySettlementBatchIdOrderBySettlementRecordIdAsc(settlementBatchId);
        if (settlementRecords.isEmpty()) {
            throw new IllegalStateException("Settlement batch has no settlement records");
        }

        List<Long> clearingRecordIds = settlementRecords.stream()
                .map(SettlementRecord::getClearingRecordId).toList();
        List<ClearingRecord> clearingRecords = clearingRecordRepository.findAllById(clearingRecordIds);
        if (clearingRecords.size() != clearingRecordIds.size()) {
            throw new IllegalStateException("One or more source clearing records are missing");
        }
        for (ClearingRecord clearingRecord : clearingRecords) {
            if (!"IN_SETTLEMENT".equals(clearingRecord.getRecordStatus())) {
                throw new IllegalStateException("Clearing record is not IN_SETTLEMENT: "
                        + clearingRecord.getClearingRecordId());
            }
            clearingRecord.setRecordStatus("SETTLED");
        }
        for (SettlementRecord settlementRecord : settlementRecords) {
            settlementRecord.setRecordStatus("SETTLED");
        }

        clearingRecordRepository.saveAll(clearingRecords);
        settlementRecordRepository.saveAll(settlementRecords);
        batch.setSettlementStatus("SETTLED");
        batch.setSettledAt(LocalDateTime.now());
        return toBatchResponse(settlementBatchRepository.save(batch));
    }

    @Transactional(readOnly = true)
    public List<SettlementBatchResponse> getAllSettlements() {
        return settlementBatchRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toBatchResponse).toList();
    }

    @Transactional(readOnly = true)
    public SettlementBatchResponse getSettlement(Long settlementBatchId) {
        return toBatchResponse(findSettlementBatch(settlementBatchId));
    }

    @Transactional(readOnly = true)
    public List<SettlementRecordResponse> getSettlementRecords(Long settlementBatchId) {
        findSettlementBatch(settlementBatchId);
        return settlementRecordRepository.findBySettlementBatchIdOrderBySettlementRecordIdAsc(settlementBatchId)
                .stream().map(this::toRecordResponse).toList();
    }

    @Transactional(readOnly = true)
    public SettlementRecordResponse getSettlementRecord(Long settlementRecordId) {
        if (settlementRecordId == null || settlementRecordId <= 0) {
            throw new IllegalArgumentException("Settlement record ID must be positive");
        }
        SettlementRecord record = settlementRecordRepository.findById(settlementRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Settlement record not found: " + settlementRecordId));
        return toRecordResponse(record);
    }

    private void validateRates(BigDecimal acquirerRate, BigDecimal networkRate, BigDecimal taxRate) {
        if (acquirerRate == null || networkRate == null || taxRate == null
                || acquirerRate.signum() < 0 || networkRate.signum() < 0 || taxRate.signum() < 0
                || taxRate.compareTo(ONE_HUNDRED) > 0
                || acquirerRate.add(networkRate).compareTo(ONE_HUNDRED) >= 0) {
            throw new IllegalArgumentException("Fee rates are invalid; acquirer plus network fees must be below 100 percent and tax must be between 0 and 100 percent");
        }
    }

    private BigDecimal calculatePercentage(BigDecimal amount, BigDecimal rate) {
        return amount.multiply(rate).divide(ONE_HUNDRED, 2, RoundingMode.HALF_UP);
    }

    private ClearingBatch findClearingBatch(Long id) {
        return clearingBatchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Clearing batch not found: " + id));
    }

    private SettlementBatch findSettlementBatch(Long id) {
        if (id == null || id <= 0) throw new IllegalArgumentException("Settlement batch ID must be positive");
        return settlementBatchRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Settlement batch not found: " + id));
    }

    private String requiredText(String value, String field) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(field + " is required");
        return value.trim();
    }

    private SettlementFeeProfileResponse toFeeProfileResponse(SettlementFeeProfile p) {
        return new SettlementFeeProfileResponse(p.getSettlementFeeProfileId(), p.getMerchantCode(),
                p.getAcquirerFeeRate(), p.getNetworkFeeRate(), p.getTaxRate(), p.getStatus(),
                p.getCreatedAt(), p.getUpdatedAt());
    }

    private SettlementBatchResponse toBatchResponse(SettlementBatch b) {
        return new SettlementBatchResponse(b.getSettlementBatchId(), b.getSettlementReference(),
                b.getClearingBatchId(), b.getMerchantCode(), b.getCurrencyCode(), b.getRecordCount(),
                b.getGrossAmount(), b.getAcquirerFeeAmount(), b.getNetworkFeeAmount(), b.getTaxAmount(),
                b.getNetSettlementAmount(), b.getSettlementStatus(), b.getCreatedAt(), b.getSettledAt());
    }

    private SettlementRecordResponse toRecordResponse(SettlementRecord r) {
        return new SettlementRecordResponse(r.getSettlementRecordId(), r.getSettlementBatchId(),
                r.getClearingRecordId(), r.getSettlementRecordReference(), r.getGrossAmount(),
                r.getAcquirerFeeAmount(), r.getNetworkFeeAmount(), r.getTaxAmount(),
                r.getNetSettlementAmount(), r.getRecordStatus(), r.getCreatedAt());
    }
}
