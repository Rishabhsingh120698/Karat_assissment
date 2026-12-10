package com.discover.authorization.merchantportal.controller;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.discover.authorization.merchant.entity.*;
import com.discover.authorization.merchantportal.dto.*;
import com.discover.authorization.merchantportal.service.MerchantPortalService;
import com.discover.authorization.entity.*;
import com.discover.authorization.settlement.entity.*;

@RestController
@RequestMapping("/api/merchant-portal")
public class MerchantPortalController {
 private final MerchantPortalService service;
 public MerchantPortalController(MerchantPortalService service){this.service=service;}
 @GetMapping("/profile") public MerchantProfileResponse profile(Authentication a){return service.profile(a.getName());}
 @GetMapping("/mapping") public MerchantUserMappingResponse mapping(Authentication a){return service.mappingFor(a.getName());}
 @GetMapping("/stores") public List<MerchantStore> stores(Authentication a){return service.stores(a.getName());}
 @GetMapping("/terminals") public List<PosTerminal> terminals(Authentication a){return service.terminals(a.getName());}
 @GetMapping("/pos-terminals") public List<MerchantTerminalOptionResponse> terminalOptions(Authentication a){return service.terminalOptions(a.getName());}
 @GetMapping("/transactions") public Page<AuthorizationTransaction> transactions(Authentication a,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE_TIME) LocalDateTime to){if(page<0||size<1||size>100)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"page must be >=0 and size must be 1..100");if((from==null)!=(to==null))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide both from and to timestamps");if(from!=null&&to.isBefore(from))throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"to must be after from");return service.transactions(a.getName(),page,size,from,to);}
 @GetMapping("/refunds") public Page<PaymentRefund> refunds(Authentication a,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){if(page<0||size<1||size>100)throw new org.springframework.web.server.ResponseStatusException(HttpStatus.BAD_REQUEST,"page must be >=0 and size must be 1..100");return service.refunds(a.getName(),page,size);}
 @GetMapping("/settlements") public List<SettlementBatch> settlements(Authentication a){return service.settlements(a.getName());}
 @GetMapping("/settlements/{batchId}/records") public List<SettlementRecord> settlementRecords(Authentication a,@PathVariable Long batchId){return service.settlementRecords(a.getName(),batchId);}
 @GetMapping("/dashboard") public DashboardResponse dashboard(Authentication a){return service.dashboard(a.getName());}
 @GetMapping(value="/statements/transactions.csv",produces="text/csv") public ResponseEntity<ByteArrayResource> export(Authentication a){byte[] bytes=service.transactionCsv(a.getName());return ResponseEntity.ok().contentType(MediaType.parseMediaType("text/csv")).header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=merchant-transactions.csv").body(new ByteArrayResource(bytes));}
}
