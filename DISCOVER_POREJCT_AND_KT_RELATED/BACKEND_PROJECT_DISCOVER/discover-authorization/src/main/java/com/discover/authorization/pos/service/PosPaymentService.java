package com.discover.authorization.pos.service;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.discover.authorization.merchant.entity.Merchant;
import com.discover.authorization.merchant.entity.PosTerminal;
import com.discover.authorization.merchant.repository.MerchantRepository;
import com.discover.authorization.merchant.repository.PosTerminalRepository;
import com.discover.authorization.merchantportal.entity.MerchantUserMapping;
import com.discover.authorization.merchantportal.repository.MerchantUserMappingRepository;
import com.discover.authorization.entity.AuthorizationTransaction;
import com.discover.authorization.entity.AuthorizationHold;
import com.discover.authorization.repository.AuthorizationRepository;
import com.discover.authorization.repository.AuthorizationHoldRepository;
import com.discover.authorization.routing.dto.GatewayPaymentRequest;
import com.discover.authorization.routing.dto.GatewayAuthorizationResponse;
import com.discover.authorization.routing.service.PaymentRoutingService;
import com.discover.authorization.service.AuthorizationHoldService;
import com.discover.authorization.pos.dto.*;
import com.discover.authorization.pos.entity.PosPayment;
import com.discover.authorization.pos.repository.PosPaymentRepository;

@Service
public class PosPaymentService {
 private final MerchantUserMappingRepository mappings; private final MerchantRepository merchants; private final PosTerminalRepository terminals; private final PosPaymentRepository payments; private final PaymentRoutingService routing; private final AuthorizationRepository authorizations; private final AuthorizationHoldRepository holds; private final AuthorizationHoldService holdService;
 public PosPaymentService(MerchantUserMappingRepository mappings,MerchantRepository merchants,PosTerminalRepository terminals,PosPaymentRepository payments,PaymentRoutingService routing,AuthorizationRepository authorizations,AuthorizationHoldRepository holds,AuthorizationHoldService holdService){this.mappings=mappings;this.merchants=merchants;this.terminals=terminals;this.payments=payments;this.routing=routing;this.authorizations=authorizations;this.holds=holds;this.holdService=holdService;}
 @Transactional public PosPaymentResponse purchase(String username,PosPurchaseRequest r){
  if(payments.existsByTransactionReference(r.getTransactionReference())) throw new ResponseStatusException(HttpStatus.CONFLICT,"POS transaction reference already exists");
  MerchantUserMapping mapping=mappings.findByUsernameAndStatus(username,"ACTIVE").orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"No active merchant mapping"));
  Merchant merchant=merchants.findById(mapping.getMerchantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Merchant not found"));
  PosTerminal terminal=terminals.findByTerminalCode(r.getTerminalCode()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Terminal not found"));
  if(!terminal.getStore().getMerchant().getMerchantId().equals(merchant.getMerchantId())) throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Terminal does not belong to authenticated merchant");
  if(!"ACTIVE".equals(merchant.getStatus())||!"ACTIVE".equals(terminal.getStatus())||!"ACTIVE".equals(terminal.getStore().getStatus())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Merchant, store and terminal must be ACTIVE");
  GatewayPaymentRequest gr=new GatewayPaymentRequest();gr.setTransactionReference(r.getTransactionReference());gr.setMerchantCode(merchant.getMerchantCode());gr.setTerminalCode(terminal.getTerminalCode());gr.setCardToken(r.getCardToken());gr.setAmount(r.getAmount());gr.setCurrencyCode(r.getCurrencyCode());gr.setMcc(merchant.getMcc());
  GatewayAuthorizationResponse result=routing.routeAndAuthorize(gr);
  PosPayment p=new PosPayment();p.setTransactionReference(r.getTransactionReference());p.setMerchantCode(merchant.getMerchantCode());p.setTerminalCode(terminal.getTerminalCode());p.setAmount(r.getAmount());p.setCurrencyCode(r.getCurrencyCode());p.setCreatedBy(username);p.setStatus(result.getProcessingStatus());p.setMessage(result.getProcessingMessage());
  if(result.getIssuerResponse()!=null){Long authId=result.getIssuerResponse().getAuthorizationTransactionId();p.setAuthorizationTransactionId(authId);if("APPROVED".equals(result.getIssuerResponse().getAuthorizationStatus())){AuthorizationHold h=holds.findByAuthorizationTransactionId(authId).orElse(null);if(h!=null)p.setHoldId(h.getHoldId());p.setStatus("AUTHORIZED");}else p.setStatus("DECLINED");}
  PosPayment saved=payments.save(p);return response(saved);
 }
 @Transactional(readOnly=true) public PosPaymentResponse get(String username,Long id){String code=merchantCode(username);PosPayment p=payments.findByPosPaymentIdAndMerchantCode(id,code).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"POS payment not found"));return response(p);}
 @Transactional(readOnly=true) public List<PosPaymentResponse> terminalHistory(String username,String terminalCode){String code=merchantCode(username);PosTerminal t=terminals.findByTerminalCode(terminalCode).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Terminal not found"));if(!code.equals(t.getStore().getMerchant().getMerchantCode()))throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Terminal not found");return payments.findTop100ByTerminalCodeOrderByCreatedAtDesc(terminalCode).stream().map(this::response).toList();}
 @Transactional public PosPaymentResponse capture(String username,Long id){PosPayment p=owned(username,id);if(!"AUTHORIZED".equals(p.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only AUTHORIZED POS payments can be captured");if(p.getHoldId()==null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Authorization hold not found");var hold=holdService.captureHold(p.getHoldId());p.setStatus("CAPTURED");p.setMessage("Payment captured successfully");return response(payments.save(p));}
 @Transactional public PosPaymentResponse cancel(String username,Long id){PosPayment p=owned(username,id);if(!"AUTHORIZED".equals(p.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only AUTHORIZED payments can be cancelled");if(p.getHoldId()!=null)holdService.releaseHold(p.getHoldId());p.setStatus("CANCELLED");p.setMessage("Authorization hold released; payment cancelled before capture");return response(payments.save(p));}
 @Transactional(readOnly=true) public List<PosPaymentResponse> merchantHistory(String username){String code=merchantCode(username);return payments.findTop100ByMerchantCodeOrderByCreatedAtDesc(code).stream().map(this::response).toList();}
 private PosPayment owned(String username,Long id){return payments.findByPosPaymentIdAndMerchantCode(id,merchantCode(username)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"POS payment not found"));}
 private String merchantCode(String username){MerchantUserMapping m=mappings.findByUsernameAndStatus(username,"ACTIVE").orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"No active merchant mapping"));return merchants.findById(m.getMerchantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Merchant not found")).getMerchantCode();}
 private PosPaymentResponse response(PosPayment p){return new PosPaymentResponse(p.getPosPaymentId(),p.getTransactionReference(),p.getMerchantCode(),p.getTerminalCode(),p.getAuthorizationTransactionId(),p.getHoldId(),p.getAmount(),p.getCurrencyCode(),p.getStatus(),p.getMessage(),p.getCreatedAt());}
}
