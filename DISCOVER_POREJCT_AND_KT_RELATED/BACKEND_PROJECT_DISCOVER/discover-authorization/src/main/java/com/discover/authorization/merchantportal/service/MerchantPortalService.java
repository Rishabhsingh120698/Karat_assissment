package com.discover.authorization.merchantportal.service;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.discover.authorization.merchant.entity.*;
import com.discover.authorization.merchant.repository.*;
import com.discover.authorization.merchantportal.dto.*;
import com.discover.authorization.merchantportal.entity.MerchantUserMapping;
import com.discover.authorization.merchantportal.repository.MerchantUserMappingRepository;
import com.discover.authorization.security.entity.*;
import com.discover.authorization.security.repository.AppUserRepository;
import com.discover.authorization.repository.*;
import com.discover.authorization.entity.*;
import com.discover.authorization.settlement.entity.*;
import com.discover.authorization.settlement.repository.*;

@Service
public class MerchantPortalService {
 private final MerchantUserMappingRepository mappings; private final MerchantRepository merchants; private final AppUserRepository users;
 private final MerchantStoreRepository stores; private final PosTerminalRepository terminals; private final AuthorizationRepository authorizations;
 private final PaymentRefundRepository refunds; private final SettlementBatchRepository batches; private final SettlementRecordRepository settlementRecords;
 public MerchantPortalService(MerchantUserMappingRepository mappings,MerchantRepository merchants,AppUserRepository users,MerchantStoreRepository stores,PosTerminalRepository terminals,AuthorizationRepository authorizations,PaymentRefundRepository refunds,SettlementBatchRepository batches,SettlementRecordRepository settlementRecords){this.mappings=mappings;this.merchants=merchants;this.users=users;this.stores=stores;this.terminals=terminals;this.authorizations=authorizations;this.refunds=refunds;this.batches=batches;this.settlementRecords=settlementRecords;}
 @Transactional
 public MerchantUserMappingResponse mapUser(MerchantUserMappingRequest request){
  AppUser user=users.findByUsername(request.getUsername().trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Application user not found"));
  if(user.getRole()!=UserRole.MERCHANT) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Only users with MERCHANT role can be mapped");
  Merchant merchant=merchants.findByMerchantCode(request.getMerchantCode().trim()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Merchant code not found"));
  MerchantUserMapping mapping=mappings.findByUsername(user.getUsername()).orElseGet(()->new MerchantUserMapping());
  mapping.setUsername(user.getUsername());mapping.setMerchantId(merchant.getMerchantId());mapping.setStatus("ACTIVE");mapping=mappings.save(mapping);
  return mapResponse(mapping,merchant);
 }
 @Transactional(readOnly=true)
 public List<MerchantUserMappingResponse> allMappings(){
  return mappings.findAll().stream().map(m -> mapResponse(m, merchant(m.getMerchantId()))).collect(Collectors.toList());
 }
 @Transactional(readOnly=true) public MerchantUserMappingResponse mappingFor(String username){MerchantUserMapping m=activeMapping(username);Merchant merchant=merchant(m.getMerchantId());return mapResponse(m,merchant);}
 @Transactional(readOnly=true) public MerchantProfileResponse profile(String username){Merchant m=currentMerchant(username);return new MerchantProfileResponse(m.getMerchantId(),m.getMerchantCode(),m.getLegalName(),m.getDisplayName(),m.getMcc(),m.getStatus(),m.getCreatedAt());}
 @Transactional(readOnly=true) public List<MerchantStore> stores(String username){return stores.findByMerchant_MerchantId(currentMerchant(username).getMerchantId());}
 @Transactional(readOnly=true) public List<PosTerminal> terminals(String username){Long merchantId=currentMerchant(username).getMerchantId();return terminals.findByStore_Merchant_MerchantId(merchantId);}
 @Transactional(readOnly=true) public List<MerchantTerminalOptionResponse> terminalOptions(String username){
  Long merchantId=currentMerchant(username).getMerchantId();
  return terminals.findByStore_Merchant_MerchantId(merchantId).stream()
   .filter(t -> "ACTIVE".equals(t.getStatus()))
   .map(t -> new MerchantTerminalOptionResponse(t.getTerminalId(),t.getTerminalCode(),t.getTerminalName(),t.getTerminalType(),t.getStatus(),t.getStore().getStoreId(),t.getStore().getStoreName()))
   .collect(Collectors.toList());
 }
 @Transactional(readOnly=true) public Page<AuthorizationTransaction> transactions(String username,int page,int size,LocalDateTime from,LocalDateTime to){String code=currentMerchant(username).getMerchantCode();Pageable p=PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"processedAt"));if(from!=null&&to!=null)return authorizations.findByMerchantIdAndProcessedAtBetween(code,from,to,p);return authorizations.findByMerchantId(code,p);}
 @Transactional(readOnly=true) public Page<PaymentRefund> refunds(String username,int page,int size){String code=currentMerchant(username).getMerchantCode();return refunds.findMerchantRefunds(code,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt")));}
 @Transactional(readOnly=true) public List<SettlementBatch> settlements(String username){return batches.findByMerchantCodeOrderByCreatedAtDesc(currentMerchant(username).getMerchantCode());}
 @Transactional(readOnly=true) public List<SettlementRecord> settlementRecords(String username,Long batchId){String code=currentMerchant(username).getMerchantCode();SettlementBatch batch=batches.findById(batchId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Settlement batch not found"));if(!code.equals(batch.getMerchantCode()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Settlement batch not found");return settlementRecords.findBySettlementBatchIdOrderBySettlementRecordIdAsc(batchId);}
 @Transactional(readOnly=true) public DashboardResponse dashboard(String username){String code=currentMerchant(username).getMerchantCode();long tx=authorizations.countByMerchantId(code);long approved=authorizations.countByMerchantIdAndAuthorizationStatus(code,"APPROVED");long declined=authorizations.countByMerchantIdAndAuthorizationStatus(code,"DECLINED");BigDecimal amount=zero(authorizations.sumAmountByMerchantId(code));long refundCount=refunds.countMerchantRefunds(code);BigDecimal refundAmount=zero(refunds.sumMerchantRefunds(code));long settlementCount=batches.countByMerchantCode(code);return new DashboardResponse(code,tx,approved,declined,amount,refundCount,refundAmount,settlementCount,zero(batches.sumGrossByMerchantCode(code)),zero(batches.sumNetByMerchantCode(code)));}
 @Transactional(readOnly=true) public byte[] transactionCsv(String username){String code=currentMerchant(username).getMerchantCode();List<AuthorizationTransaction> rows=authorizations.findByMerchantId(code,PageRequest.of(0,10000,Sort.by(Sort.Direction.DESC,"processedAt"))).getContent();ByteArrayOutputStream out=new ByteArrayOutputStream();try(PrintWriter w=new PrintWriter(out)){w.println("transactionId,reference,amount,currency,status,responseCode,type,processedAt");for(AuthorizationTransaction a:rows){w.printf("%s,%s,%s,%s,%s,%s,%s,%s%n",a.getAuthorizationTransactionId(),csv(a.getTransactionReference()),a.getTransactionAmount(),a.getCurrencyCode(),a.getAuthorizationStatus(),a.getResponseCode(),a.getTransactionType(),a.getProcessedAt());}}return out.toByteArray();}
 private MerchantUserMapping activeMapping(String username){return mappings.findByUsernameAndStatus(username,"ACTIVE").orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"No active merchant account mapping exists for this user"));}
 private Merchant currentMerchant(String username){MerchantUserMapping m=activeMapping(username);return merchant(m.getMerchantId());}
 private Merchant merchant(Long id){return merchants.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Mapped merchant no longer exists"));}
 private MerchantUserMappingResponse mapResponse(MerchantUserMapping m,Merchant merchant){return new MerchantUserMappingResponse(m.getMappingId(),m.getUsername(),merchant.getMerchantId(),merchant.getMerchantCode(),merchant.getDisplayName(),m.getStatus());}
 private BigDecimal zero(BigDecimal v){return v==null?BigDecimal.ZERO:v;}
 private String csv(String v){return v==null?"":"\""+v.replace("\"","\"\"")+"\"";}
}
