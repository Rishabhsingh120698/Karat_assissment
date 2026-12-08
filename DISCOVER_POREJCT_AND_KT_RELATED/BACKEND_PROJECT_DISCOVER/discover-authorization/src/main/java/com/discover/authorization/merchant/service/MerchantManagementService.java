package com.discover.authorization.merchant.service;
import com.discover.authorization.merchant.dto.*;
import com.discover.authorization.merchant.entity.*;
import com.discover.authorization.merchant.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service
public class MerchantManagementService {
 private final MerchantRepository merchants; private final MerchantStoreRepository stores; private final PosTerminalRepository terminals;
 public MerchantManagementService(MerchantRepository m,MerchantStoreRepository s,PosTerminalRepository t){merchants=m;stores=s;terminals=t;}
 @Transactional public Merchant createMerchant(MerchantRequest r){
  if(merchants.existsByMerchantCode(r.getMerchantCode())) throw new IllegalArgumentException("Merchant code already exists");
  Merchant m=new Merchant(); m.setMerchantCode(r.getMerchantCode()); m.setLegalName(r.getLegalName()); m.setDisplayName(r.getDisplayName()); m.setMcc(r.getMcc()); return merchants.save(m);
 }
 @Transactional(readOnly=true) public List<Merchant> getMerchants(){return merchants.findAll();}
 @Transactional(readOnly=true) public Merchant getMerchant(Long id){return merchants.findById(id).orElseThrow(()->new IllegalArgumentException("Merchant not found: "+id));}
 @Transactional public Merchant updateMerchant(Long id,MerchantRequest r){
  Merchant m=getMerchant(id); if(!m.getMerchantCode().equals(r.getMerchantCode())&&merchants.existsByMerchantCode(r.getMerchantCode())) throw new IllegalArgumentException("Merchant code already exists");
  m.setMerchantCode(r.getMerchantCode());m.setLegalName(r.getLegalName());m.setDisplayName(r.getDisplayName());m.setMcc(r.getMcc());return m;
 }
 @Transactional public MerchantStore createStore(Long id,StoreRequest r){
  Merchant m=getMerchant(id); if(!"ACTIVE".equals(m.getStatus()))throw new IllegalStateException("Merchant is inactive");
  if(stores.existsByStoreCode(r.getStoreCode()))throw new IllegalArgumentException("Store code already exists");
  MerchantStore s=new MerchantStore();s.setStoreCode(r.getStoreCode());s.setStoreName(r.getStoreName());s.setAddressLine(r.getAddressLine());s.setCity(r.getCity());s.setState(r.getState());s.setCountryCode(r.getCountryCode().toUpperCase());s.setMerchant(m);return stores.save(s);
 }
 @Transactional(readOnly=true) public List<MerchantStore> getStores(Long id){getMerchant(id);return stores.findByMerchant_MerchantId(id);}
 @Transactional public PosTerminal createTerminal(Long id,TerminalRequest r){
  MerchantStore s=stores.findById(id).orElseThrow(()->new IllegalArgumentException("Store not found: "+id));
  if(!"ACTIVE".equals(s.getStatus())||!"ACTIVE".equals(s.getMerchant().getStatus()))throw new IllegalStateException("Merchant/store is inactive");
  if(terminals.existsByTerminalCode(r.getTerminalCode()))throw new IllegalArgumentException("Terminal code already exists");
  PosTerminal p=new PosTerminal();p.setTerminalCode(r.getTerminalCode());p.setTerminalName(r.getTerminalName());p.setTerminalType(r.getTerminalType());p.setStore(s);return terminals.save(p);
 }
 @Transactional(readOnly=true) public List<PosTerminal> getTerminals(Long id){if(!stores.existsById(id))throw new IllegalArgumentException("Store not found: "+id);return terminals.findByStore_StoreId(id);}
 @Transactional public PosTerminal changeStatus(Long id,String status){PosTerminal p=terminals.findById(id).orElseThrow(()->new IllegalArgumentException("Terminal not found: "+id));p.setStatus(status);return p;}
}