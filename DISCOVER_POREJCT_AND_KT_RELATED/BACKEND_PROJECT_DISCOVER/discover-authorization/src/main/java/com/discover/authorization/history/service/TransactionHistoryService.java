package com.discover.authorization.history.service;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.entity.Account;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.LedgerEntry;
import com.discover.authorization.history.dto.AccountStatementResponse;
import com.discover.authorization.history.dto.SettlementStatementResponse;
import com.discover.authorization.history.dto.TransactionHistoryResponse;
import com.discover.authorization.repository.AccountRepository;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.LedgerEntryRepository;
import com.discover.authorization.settlement.entity.SettlementBatch;
import com.discover.authorization.settlement.entity.SettlementRecord;
import com.discover.authorization.settlement.repository.SettlementBatchRepository;
import com.discover.authorization.settlement.repository.SettlementRecordRepository;

@Service
@Transactional(readOnly = true)
public class TransactionHistoryService {
    private final AccountRepository accountRepository;
    private final AuthorizationRepository authorizationRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final SettlementBatchRepository settlementBatchRepository;
    private final SettlementRecordRepository settlementRecordRepository;

    public TransactionHistoryService(AccountRepository accountRepository,
            AuthorizationRepository authorizationRepository,
            LedgerEntryRepository ledgerEntryRepository,
            SettlementBatchRepository settlementBatchRepository,
            SettlementRecordRepository settlementRecordRepository) {
        this.accountRepository = accountRepository;
        this.authorizationRepository = authorizationRepository;
        this.ledgerEntryRepository = ledgerEntryRepository;
        this.settlementBatchRepository = settlementBatchRepository;
        this.settlementRecordRepository = settlementRecordRepository;
    }

    public Page<TransactionHistoryResponse> customerHistory(Long customerId, LocalDate from,
            LocalDate to, int page, int size) {
        if (customerId == null || accountRepository.findByCustomer_CustomerId(customerId).isEmpty()) {
            throw new IllegalArgumentException("Customer does not exist or has no accounts");
        }
        validateDates(from, to);
        List<Long> accountIds = accountRepository.findByCustomer_CustomerId(customerId)
                .stream().map(Account::getAccountId).collect(Collectors.toList());
        return authorizationRepository.findCustomerHistoryBetween(accountIds, start(from), end(to), pageable(page,size))
                .map(this::toTransactionResponse);
    }

    public Page<TransactionHistoryResponse> merchantHistory(String merchantCode, LocalDate from,
            LocalDate to, int page, int size) {
        if (merchantCode == null || merchantCode.isBlank()) throw new IllegalArgumentException("Merchant code is required");
        validateDates(from, to);
        return authorizationRepository.findMerchantHistoryBetween(merchantCode, start(from), end(to), pageable(page,size))
                .map(this::toTransactionResponse);
    }

    public Page<AccountStatementResponse> accountStatement(Long accountId, LocalDate from,
            LocalDate to, int page, int size) {
        if (!accountRepository.existsById(accountId)) throw new IllegalArgumentException("Account not found: " + accountId);
        validateDates(from, to);
        return ledgerEntryRepository.findByAccountIdAndCreatedAtBetween(accountId, start(from), end(to), ledgerPageable(page,size))
                .map(this::toStatementResponse);
    }

    public SettlementStatementResponse settlementStatement(Long settlementBatchId) {
        SettlementBatch batch = settlementBatchRepository.findById(settlementBatchId)
                .orElseThrow(() -> new IllegalArgumentException("Settlement batch not found: " + settlementBatchId));
        List<SettlementRecord> records = settlementRecordRepository
                .findBySettlementBatchIdOrderBySettlementRecordIdAsc(settlementBatchId);
        return new SettlementStatementResponse(batch.getSettlementBatchId(), batch.getSettlementReference(),
                batch.getClearingBatchId(), batch.getMerchantCode(), batch.getCurrencyCode(),
                batch.getRecordCount(), batch.getGrossAmount(), batch.getAcquirerFeeAmount(),
                batch.getNetworkFeeAmount(), batch.getTaxAmount(), batch.getNetSettlementAmount(),
                batch.getSettlementStatus(), batch.getCreatedAt(), batch.getSettledAt(), records);
    }

    public ByteArrayInputStream exportAccountStatementCsv(Long accountId, LocalDate from, LocalDate to) {
        if (!accountRepository.existsById(accountId)) throw new IllegalArgumentException("Account not found: " + accountId);
        validateDates(from, to);
        List<LedgerEntry> entries = ledgerEntryRepository.findByAccountIdOrderByCreatedAtDesc(accountId)
                .stream().filter(e -> !e.getCreatedAt().isBefore(start(from)) && !e.getCreatedAt().isAfter(end(to)))
                .collect(Collectors.toList());
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try (PrintWriter writer = new PrintWriter(output, true, StandardCharsets.UTF_8)) {
            writer.println("ledgerEntryId,entryReference,sourceType,sourceId,entryType,amount,currencyCode,description,createdAt");
            for (LedgerEntry e : entries) {
                writer.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s%n", e.getLedgerEntryId(), csv(e.getEntryReference()),
                        csv(e.getSourceType()), e.getSourceId(), csv(e.getEntryType()), e.getAmount(),
                        csv(e.getCurrencyCode()), csv(e.getDescription()), e.getCreatedAt());
            }
        }
        return new ByteArrayInputStream(output.toByteArray());
    }

    private TransactionHistoryResponse toTransactionResponse(AuthorizationTransaction a) {
        return new TransactionHistoryResponse(a.getAuthorizationTransactionId(), a.getTransactionReference(),
                a.getAccountId(), a.getCardId(), a.getTransactionAmount(), a.getCurrencyCode(), a.getMerchantId(),
                a.getTransactionType(), a.getAuthorizationStatus(), a.getResponseCode(), a.getResponseMessage(), a.getProcessedAt());
    }
    private AccountStatementResponse toStatementResponse(LedgerEntry e) {
        return new AccountStatementResponse(e.getLedgerEntryId(), e.getEntryReference(), e.getSourceType(),
                e.getSourceId(), e.getEntryType(), e.getAmount(), e.getCurrencyCode(), e.getDescription(), e.getCreatedAt());
    }
    private Pageable ledgerPageable(int page, int size) {
        validatePage(page, size);
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
    private Pageable pageable(int page, int size) {
        validatePage(page, size);
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "processedAt"));
    }
    private void validatePage(int page, int size) {
        if (page < 0 || size < 1 || size > 200) throw new IllegalArgumentException("Page must be >= 0 and size must be between 1 and 200");
    }
    private void validateDates(LocalDate from, LocalDate to) {
        if (from == null || to == null) throw new IllegalArgumentException("fromDate and toDate are required");
        if (from.isAfter(to)) throw new IllegalArgumentException("fromDate cannot be after toDate");
        if (from.isBefore(LocalDate.of(2000,1,1))) throw new IllegalArgumentException("fromDate is outside supported range");
    }
    private LocalDateTime start(LocalDate date) { return date.atStartOfDay(); }
    private LocalDateTime end(LocalDate date) { return date.atTime(LocalTime.MAX); }
    private String csv(String value) { return value == null ? "" : "\"" + value.replace("\"", "\"\"") + "\""; }
}
