package com.discover.authorization.pos.cash.service;
import java.math.BigDecimal; import java.util.List;
import org.springframework.http.HttpStatus; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import org.springframework.web.server.ResponseStatusException;
import com.discover.authorization.merchant.entity.Merchant; import com.discover.authorization.merchant.repository.MerchantRepository; import com.discover.authorization.merchantportal.entity.MerchantUserMapping; import com.discover.authorization.merchantportal.repository.MerchantUserMappingRepository;
import com.discover.authorization.pos.cash.dto.*; import com.discover.authorization.pos.cash.entity.PosCashSale; import com.discover.authorization.pos.cash.repository.PosCashSaleRepository; import com.discover.authorization.pos.shift.entity.PosShift; import com.discover.authorization.pos.shift.repository.PosShiftRepository;
@Service public class PosCashSaleService {
 private final MerchantUserMappingRepository mappings; private final MerchantRepository merchants; private final PosShiftRepository shifts; private final PosCashSaleRepository sales;
 public PosCashSaleService(MerchantUserMappingRepository m,MerchantRepository mr,PosShiftRepository sh,PosCashSaleRepository s){mappings=m;merchants=mr;shifts=sh;sales=s;}
 @Transactional public CashSaleResponse create(String username,CashSaleRequest r){
  if(sales.existsByTransactionReference(r.getTransactionReference())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cash sale reference already exists");
  MerchantUserMapping map=mappings.findByUsernameAndStatus(username,"ACTIVE").orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"No active merchant mapping"));
  Merchant merchant=merchants.findById(map.getMerchantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Merchant not found"));
  PosShift shift=shifts.findFirstByUsernameAndMerchantCodeAndStatusOrderByOpenedAtDesc(username,merchant.getMerchantCode(),"OPEN").orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Open a POS shift before recording a cash sale"));
  if(!shift.getTerminalCode().equals(r.getTerminalCode())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cash sale terminal must match the active shift terminal");
  if(!shift.getCurrencyCode().equals(r.getCurrencyCode())) throw new ResponseStatusException(HttpStatus.CONFLICT,"Cash sale currency must match the shift currency");
  if(r.getAmountTendered().compareTo(r.getSaleAmount())<0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Amount tendered cannot be less than sale amount");
  PosCashSale s=new PosCashSale();s.setTransactionReference(r.getTransactionReference());s.setShiftId(shift.getShiftId());s.setMerchantCode(merchant.getMerchantCode());s.setTerminalCode(shift.getTerminalCode());s.setUsername(username);s.setSaleAmount(r.getSaleAmount());s.setAmountTendered(r.getAmountTendered());s.setChangeDue(r.getAmountTendered().subtract(r.getSaleAmount()));s.setCurrencyCode(r.getCurrencyCode());
  return response(sales.save(s));
 }
 @Transactional(readOnly=true) public List<CashSaleResponse> history(String username,Long shiftId){PosShift shift=ownedShift(username,shiftId);return sales.findByShiftIdOrderByCreatedAtAsc(shift.getShiftId()).stream().map(this::response).toList();}
 @Transactional(readOnly=true) public CashSaleResponse get(String username,Long id){Merchant m=merchant(username);PosCashSale s=sales.findById(id).filter(x->x.getMerchantCode().equals(m.getMerchantCode())&&x.getUsername().equals(username)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cash sale not found"));return response(s);}
 private PosShift ownedShift(String username,Long id){Merchant m=merchant(username);return shifts.findByShiftIdAndMerchantCode(id,m.getMerchantCode()).filter(s->s.getUsername().equals(username)).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"POS shift not found"));}
 private Merchant merchant(String u){MerchantUserMapping x=mappings.findByUsernameAndStatus(u,"ACTIVE").orElseThrow(()->new ResponseStatusException(HttpStatus.FORBIDDEN,"No active merchant mapping"));return merchants.findById(x.getMerchantId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Merchant not found"));}
 private CashSaleResponse response(PosCashSale s){CashSaleResponse r=new CashSaleResponse();r.setCashSaleId(s.getCashSaleId());r.setShiftId(s.getShiftId());r.setTransactionReference(s.getTransactionReference());r.setMerchantCode(s.getMerchantCode());r.setTerminalCode(s.getTerminalCode());r.setUsername(s.getUsername());r.setSaleAmount(s.getSaleAmount());r.setAmountTendered(s.getAmountTendered());r.setChangeDue(s.getChangeDue());r.setCurrencyCode(s.getCurrencyCode());r.setStatus(s.getStatus());r.setCreatedAt(s.getCreatedAt());return r;}
}
