package com.discover.authorization.pos.cash.controller;
import java.security.Principal; import java.util.List; import jakarta.validation.Valid; import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
import com.discover.authorization.pos.cash.dto.*; import com.discover.authorization.pos.cash.service.PosCashSaleService;
@RestController @RequestMapping("/api/pos/cash-sales") public class PosCashSaleController {
 private final PosCashSaleService service; public PosCashSaleController(PosCashSaleService s){service=s;}
 @PostMapping public ResponseEntity<CashSaleResponse> create(@Valid @RequestBody CashSaleRequest r,Principal p){return ResponseEntity.ok(service.create(p.getName(),r));}
 @GetMapping("/{cashSaleId}") public ResponseEntity<CashSaleResponse> get(@PathVariable Long cashSaleId,Principal p){return ResponseEntity.ok(service.get(p.getName(),cashSaleId));}
 @GetMapping("/shift/{shiftId}") public ResponseEntity<List<CashSaleResponse>> history(@PathVariable Long shiftId,Principal p){return ResponseEntity.ok(service.history(p.getName(),shiftId));}
}
