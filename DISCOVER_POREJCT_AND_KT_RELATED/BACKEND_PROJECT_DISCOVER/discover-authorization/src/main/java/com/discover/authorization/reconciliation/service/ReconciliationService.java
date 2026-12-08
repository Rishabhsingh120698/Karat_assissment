package com.discover.authorization.reconciliation.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.discover.authorization.clearing.entity.ClearingRecord;
import com.discover.authorization.clearing.repository.ClearingRecordRepository;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.LedgerEntry;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.LedgerEntryRepository;
import com.discover.authorization.reconciliation.dto.ReconciliationItemResponse;
import com.discover.authorization.reconciliation.dto.ReconciliationRunResponse;
import com.discover.authorization.reconciliation.entity.ReconciliationItem;
import com.discover.authorization.reconciliation.entity.ReconciliationRun;
import com.discover.authorization.reconciliation.repository.ReconciliationItemRepository;
import com.discover.authorization.reconciliation.repository.ReconciliationRunRepository;
import com.discover.authorization.settlement.entity.SettlementBatch;
import com.discover.authorization.settlement.entity.SettlementRecord;
import com.discover.authorization.settlement.repository.SettlementBatchRepository;
import com.discover.authorization.settlement.repository.SettlementRecordRepository;

@Service
public class ReconciliationService {
    private final SettlementBatchRepository settlementBatchRepository;
    private final SettlementRecordRepository settlementRecordRepository;
    private final ClearingRecordRepository clearingRecordRepository;
    private final LedgerEntryRepository ledgerEntryRepository;
    private final AuthorizationRepository authorizationRepository;
    private final ReconciliationRunRepository runRepository;
    private final ReconciliationItemRepository itemRepository;

    public ReconciliationService(SettlementBatchRepository settlementBatchRepository,
            SettlementRecordRepository settlementRecordRepository,
            ClearingRecordRepository clearingRecordRepository,
            LedgerEntryRepository ledgerEntryRepository,
            AuthorizationRepository authorizationRepository,
            ReconciliationRunRepository runRepository,
            ReconciliationItemRepository itemRepository) {
        this.settlementBatchRepository=settlementBatchRepository;
        this.settlementRecordRepository=settlementRecordRepository;
        this.clearingRecordRepository=clearingRecordRepository;
        this.ledgerEntryRepository=ledgerEntryRepository;
        this.authorizationRepository=authorizationRepository;
        this.runRepository=runRepository;
        this.itemRepository=itemRepository;
    }

    @Transactional
    public ReconciliationRunResponse reconcileSettlementBatch(Long settlementBatchId) {
        SettlementBatch batch = settlementBatchRepository.findById(settlementBatchId)
            .orElseThrow(() -> new IllegalArgumentException("Settlement batch not found: " + settlementBatchId));
        if (!"SETTLED".equals(batch.getSettlementStatus())) {
            throw new IllegalStateException("Only SETTLED settlement batches can be reconciled");
        }
        List<SettlementRecord> settlementRecords = settlementRecordRepository
            .findBySettlementBatchIdOrderBySettlementRecordIdAsc(settlementBatchId);
        if (settlementRecords.isEmpty()) throw new IllegalStateException("Settlement batch has no settlement records");

        ReconciliationRun run = new ReconciliationRun();
        run.setSettlementBatchId(settlementBatchId);
        run.setRunReference("REC-" + UUID.randomUUID());
        run.setRunStatus("RUNNING");
        run = runRepository.save(run);

        List<ReconciliationItem> items = new ArrayList<>();
        BigDecimal sumGross=BigDecimal.ZERO, sumAcquirer=BigDecimal.ZERO, sumNetwork=BigDecimal.ZERO,
            sumTax=BigDecimal.ZERO, sumNet=BigDecimal.ZERO;
        Set<Long> seenAuthorizationIds = new HashSet<>();
        Set<Long> seenCaptureLedgerIds = new HashSet<>();

        for (SettlementRecord sr : settlementRecords) {
            sumGross=sumGross.add(zero(sr.getGrossAmount()));
            sumAcquirer=sumAcquirer.add(zero(sr.getAcquirerFeeAmount()));
            sumNetwork=sumNetwork.add(zero(sr.getNetworkFeeAmount()));
            sumTax=sumTax.add(zero(sr.getTaxAmount()));
            sumNet=sumNet.add(zero(sr.getNetSettlementAmount()));
            Long clearingId=sr.getClearingRecordId();
            ClearingRecord cr=clearingRecordRepository.findById(clearingId).orElse(null);
            if (cr==null) {
                items.add(item(run,sr,null,"CLEARING_RECORD_EXISTS","EXCEPTION","Source clearing record is missing",sr.getGrossAmount(),null,batch.getCurrencyCode()));
                continue;
            }
            addStatusCheck(items,run,sr,cr);
            addAmountCheck(items,run,sr,cr);
            boolean uniqueAuthorization = seenAuthorizationIds.add(cr.getAuthorizationTransactionId());
            items.add(item(run,sr,cr,"DUPLICATE_AUTHORIZATION",uniqueAuthorization?"MATCHED":"EXCEPTION",
                uniqueAuthorization?"Authorization transaction appears only once in this settlement batch":"Authorization transaction is repeated in this settlement batch",
                null,null,cr.getCurrencyCode()));
            boolean uniqueCaptureLedger = seenCaptureLedgerIds.add(cr.getCaptureLedgerEntryId());
            items.add(item(run,sr,cr,"DUPLICATE_CAPTURE_LEDGER",uniqueCaptureLedger?"MATCHED":"EXCEPTION",
                uniqueCaptureLedger?"Capture ledger entry appears only once in this settlement batch":"Capture ledger entry is repeated in this settlement batch",
                null,null,cr.getCurrencyCode()));
            addCurrencyCheck(items,run,sr,cr,batch);

            LedgerEntry ledger=ledgerEntryRepository.findById(cr.getCaptureLedgerEntryId()).orElse(null);
            if (ledger==null) {
                items.add(item(run,sr,cr,"CAPTURE_LEDGER_EXISTS","EXCEPTION","Capture ledger entry is missing",cr.getAmount(),null,cr.getCurrencyCode()));
            } else {
                boolean valid="CAPTURE".equals(ledger.getSourceType()) && "DEBIT".equals(ledger.getEntryType())
                    && ledger.getAmount()!=null && ledger.getAmount().compareTo(cr.getAmount())==0
                    && cr.getCurrencyCode().equals(ledger.getCurrencyCode());
                items.add(item(run,sr,cr,"CAPTURE_LEDGER_MATCH",valid?"MATCHED":"EXCEPTION",
                    valid?"Capture ledger entry matches clearing record":"Capture ledger source, type, amount or currency does not match clearing record",
                    cr.getAmount(),ledger.getAmount(),cr.getCurrencyCode()));
            }
            AuthorizationTransaction auth=authorizationRepository.findById(cr.getAuthorizationTransactionId()).orElse(null);
            if (auth==null) {
                items.add(item(run,sr,cr,"AUTHORIZATION_EXISTS","EXCEPTION","Source authorization transaction is missing",cr.getAmount(),null,cr.getCurrencyCode()));
            } else {
                boolean valid="APPROVED".equalsIgnoreCase(auth.getAuthorizationStatus())
                    && auth.getTransactionAmount()!=null && auth.getTransactionAmount().compareTo(cr.getAmount())==0
                    && cr.getCurrencyCode().equals(auth.getCurrencyCode());
                items.add(item(run,sr,cr,"AUTHORIZATION_MATCH",valid?"MATCHED":"EXCEPTION",
                    valid?"Approved authorization amount and currency match clearing record":"Authorization status, amount or currency does not match clearing record",
                    cr.getAmount(),auth.getTransactionAmount(),cr.getCurrencyCode()));
            }
        }
        addRecordCountCheck(items, run, batch, settlementRecords.size());
        addDuplicateSourceChecks(items, run, settlementRecords);
        addBatchTotalCheck(items,run,batch,"BATCH_GROSS_TOTAL",batch.getGrossAmount(),sumGross);
        addBatchTotalCheck(items,run,batch,"BATCH_ACQUIRER_FEE_TOTAL",batch.getAcquirerFeeAmount(),sumAcquirer);
        addBatchTotalCheck(items,run,batch,"BATCH_NETWORK_FEE_TOTAL",batch.getNetworkFeeAmount(),sumNetwork);
        addBatchTotalCheck(items,run,batch,"BATCH_TAX_TOTAL",batch.getTaxAmount(),sumTax);
        addBatchTotalCheck(items,run,batch,"BATCH_NET_TOTAL",batch.getNetSettlementAmount(),sumNet);

        int matched=(int)items.stream().filter(i->"MATCHED".equals(i.getResultStatus())).count();
        int exceptions=items.size()-matched;
        itemRepository.saveAll(items);
        run.setTotalChecks(items.size()); run.setMatchedChecks(matched); run.setExceptionChecks(exceptions);
        run.setRunStatus(exceptions==0?"MATCHED":"EXCEPTIONS_FOUND"); run.setCompletedAt(LocalDateTime.now());
        return toRunResponse(runRepository.save(run));
    }

    private void addStatusCheck(List<ReconciliationItem> items,ReconciliationRun run,SettlementRecord sr,ClearingRecord cr){
        boolean ok="SETTLED".equals(cr.getRecordStatus()) && "SETTLED".equals(sr.getRecordStatus());
        items.add(item(run,sr,cr,"SETTLEMENT_STATUS",ok?"MATCHED":"EXCEPTION",
            ok?"Settlement record and clearing record are both SETTLED":"Settlement record or clearing record is not SETTLED",null,null,cr.getCurrencyCode()));
    }
    private void addAmountCheck(List<ReconciliationItem> items,ReconciliationRun run,SettlementRecord sr,ClearingRecord cr){
        boolean ok=sr.getGrossAmount()!=null && cr.getAmount()!=null && sr.getGrossAmount().compareTo(cr.getAmount())==0;
        items.add(item(run,sr,cr,"CLEARING_SETTLEMENT_AMOUNT",ok?"MATCHED":"EXCEPTION",
            ok?"Settlement gross amount matches clearing amount":"Settlement gross amount differs from clearing amount",cr.getAmount(),sr.getGrossAmount(),cr.getCurrencyCode()));
    }
    private void addCurrencyCheck(List<ReconciliationItem> items,ReconciliationRun run,SettlementRecord sr,ClearingRecord cr,SettlementBatch batch){
        boolean ok=batch.getCurrencyCode()!=null && batch.getCurrencyCode().equals(cr.getCurrencyCode());
        items.add(item(run,sr,cr,"CURRENCY_MATCH",ok?"MATCHED":"EXCEPTION",
            ok?"Clearing record currency matches settlement batch currency":"Clearing record currency differs from settlement batch currency",null,null,cr.getCurrencyCode()));
    }

    private void addRecordCountCheck(List<ReconciliationItem> items, ReconciliationRun run, SettlementBatch batch, int actualCount) {
        boolean ok = batch.getRecordCount() != null && batch.getRecordCount() == actualCount;
        ReconciliationItem i = new ReconciliationItem();
        i.setReconciliationRunId(run.getReconciliationRunId());
        i.setCheckType("BATCH_RECORD_COUNT");
        i.setResultStatus(ok ? "MATCHED" : "EXCEPTION");
        i.setDescription(ok ? "Settlement batch record count matches its settlement records" : "Settlement batch record count differs from its settlement records");
        i.setExpectedAmount(BigDecimal.valueOf(batch.getRecordCount() == null ? 0 : batch.getRecordCount()));
        i.setActualAmount(BigDecimal.valueOf(actualCount));
        i.setCurrencyCode(batch.getCurrencyCode());
        items.add(i);
    }

    private void addDuplicateSourceChecks(List<ReconciliationItem> items, ReconciliationRun run, List<SettlementRecord> records) {
        long distinctClearingIds = records.stream().map(SettlementRecord::getClearingRecordId).distinct().count();
        boolean clearingUnique = distinctClearingIds == records.size();
        ReconciliationItem clearingCheck = new ReconciliationItem();
        clearingCheck.setReconciliationRunId(run.getReconciliationRunId());
        clearingCheck.setCheckType("DUPLICATE_CLEARING_RECORD");
        clearingCheck.setResultStatus(clearingUnique ? "MATCHED" : "EXCEPTION");
        clearingCheck.setDescription(clearingUnique ? "No clearing record is repeated in this settlement batch" : "A clearing record appears more than once in this settlement batch");
        clearingCheck.setExpectedAmount(BigDecimal.valueOf(records.size()));
        clearingCheck.setActualAmount(BigDecimal.valueOf(distinctClearingIds));
        items.add(clearingCheck);

    }

    private void addBatchTotalCheck(List<ReconciliationItem> items,ReconciliationRun run,SettlementBatch batch,String type,BigDecimal expected,BigDecimal actual){
        boolean ok=zero(expected).compareTo(zero(actual))==0;
        ReconciliationItem i=new ReconciliationItem(); i.setReconciliationRunId(run.getReconciliationRunId()); i.setCheckType(type);
        i.setResultStatus(ok?"MATCHED":"EXCEPTION"); i.setDescription(ok?"Settlement batch total matches sum of settlement records": "Settlement batch total differs from sum of settlement records");
        i.setExpectedAmount(expected); i.setActualAmount(actual); i.setCurrencyCode(batch.getCurrencyCode()); items.add(i);
    }
    private ReconciliationItem item(ReconciliationRun run,SettlementRecord sr,ClearingRecord cr,String type,String result,String description,BigDecimal expected,BigDecimal actual,String currency){
        ReconciliationItem i=new ReconciliationItem(); i.setReconciliationRunId(run.getReconciliationRunId());
        i.setSettlementRecordId(sr==null?null:sr.getSettlementRecordId()); i.setClearingRecordId(cr==null?null:cr.getClearingRecordId());
        i.setCheckType(type); i.setResultStatus(result); i.setDescription(description); i.setExpectedAmount(expected); i.setActualAmount(actual); i.setCurrencyCode(currency); return i;
    }
    private BigDecimal zero(BigDecimal v){return v==null?BigDecimal.ZERO:v;}

    @Transactional(readOnly=true)
    public ReconciliationRunResponse getRun(Long id){return toRunResponse(runRepository.findById(id).orElseThrow(()->new IllegalArgumentException("Reconciliation run not found: "+id)));}
    @Transactional(readOnly=true)
    public List<ReconciliationRunResponse> getRuns(){return runRepository.findAllByOrderByCreatedAtDesc().stream().map(this::toRunResponse).toList();}
    @Transactional(readOnly=true)
    public List<ReconciliationItemResponse> getItems(Long runId){
        if(!runRepository.existsById(runId))throw new IllegalArgumentException("Reconciliation run not found: "+runId);
        return itemRepository.findByReconciliationRunIdOrderByReconciliationItemIdAsc(runId).stream().map(this::toItemResponse).toList();
    }
    private ReconciliationRunResponse toRunResponse(ReconciliationRun r){ReconciliationRunResponse x=new ReconciliationRunResponse(); x.setReconciliationRunId(r.getReconciliationRunId());x.setRunReference(r.getRunReference());x.setSettlementBatchId(r.getSettlementBatchId());x.setRunStatus(r.getRunStatus());x.setTotalChecks(r.getTotalChecks());x.setMatchedChecks(r.getMatchedChecks());x.setExceptionChecks(r.getExceptionChecks());x.setCreatedAt(r.getCreatedAt());x.setCompletedAt(r.getCompletedAt());return x;}
    private ReconciliationItemResponse toItemResponse(ReconciliationItem i){ReconciliationItemResponse x=new ReconciliationItemResponse();x.setReconciliationItemId(i.getReconciliationItemId());x.setSettlementRecordId(i.getSettlementRecordId());x.setClearingRecordId(i.getClearingRecordId());x.setCheckType(i.getCheckType());x.setResultStatus(i.getResultStatus());x.setDescription(i.getDescription());x.setExpectedAmount(i.getExpectedAmount());x.setActualAmount(i.getActualAmount());x.setCurrencyCode(i.getCurrencyCode());x.setCreatedAt(i.getCreatedAt());return x;}
}
