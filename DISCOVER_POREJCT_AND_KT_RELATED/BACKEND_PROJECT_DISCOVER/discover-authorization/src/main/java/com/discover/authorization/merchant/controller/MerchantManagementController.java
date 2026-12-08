package com.discover.authorization.merchant.controller;
import com.discover.authorization.merchant.dto.*;
import com.discover.authorization.merchant.entity.*;
import com.discover.authorization.merchant.service.MerchantManagementService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api")
public class MerchantManagementController {
 private final MerchantManagementService service;
 public MerchantManagementController(MerchantManagementService s){service=s;}
 @PostMapping("/merchants") @ResponseStatus(HttpStatus.CREATED) public Merchant create(@Valid @RequestBody MerchantRequest r){return service.createMerchant(r);}
 @GetMapping("/merchants") public List<Merchant> all(){return service.getMerchants();}
 @GetMapping("/merchants/{id}") public Merchant one(@PathVariable Long id){return service.getMerchant(id);}
 @PutMapping("/merchants/{id}") public Merchant update(@PathVariable Long id,@Valid @RequestBody MerchantRequest r){return service.updateMerchant(id,r);}
 @PostMapping("/merchants/{id}/stores") @ResponseStatus(HttpStatus.CREATED) public MerchantStore createStore(@PathVariable Long id,@Valid @RequestBody StoreRequest r){return service.createStore(id,r);}
 @GetMapping("/merchants/{id}/stores") public List<MerchantStore> stores(@PathVariable Long id){return service.getStores(id);}
 @PostMapping("/stores/{id}/terminals") @ResponseStatus(HttpStatus.CREATED) public PosTerminal createTerminal(@PathVariable Long id,@Valid @RequestBody TerminalRequest r){return service.createTerminal(id,r);}
 @GetMapping("/stores/{id}/terminals") public List<PosTerminal> terminals(@PathVariable Long id){return service.getTerminals(id);}
 @PatchMapping("/terminals/{id}/status") public PosTerminal status(@PathVariable Long id,@Valid @RequestBody StatusRequest r){return service.changeStatus(id,r.getStatus());}
}