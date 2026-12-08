package com.discover.authorization.pos.controller;
import java.security.Principal; import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity; import org.springframework.web.bind.annotation.*;
import com.discover.authorization.pos.dto.*; import com.discover.authorization.pos.service.PosPaymentService;
@RestController @RequestMapping("/api/pos")
public class PosPaymentController {
 private final PosPaymentService service; public PosPaymentController(PosPaymentService service){this.service=service;}
 @PostMapping("/transactions") public ResponseEntity<PosPaymentResponse> purchase(@Valid @RequestBody PosPurchaseRequest r,Principal p){return ResponseEntity.ok(service.purchase(p.getName(),r));}
 @GetMapping("/transactions/{id}") public ResponseEntity<PosPaymentResponse> get(@PathVariable Long id,Principal p){return ResponseEntity.ok(service.get(p.getName(),id));}
 @PostMapping("/transactions/{id}/capture") public ResponseEntity<PosPaymentResponse> capture(@PathVariable Long id,Principal p){return ResponseEntity.ok(service.capture(p.getName(),id));}
 @PostMapping("/transactions/{id}/cancel") public ResponseEntity<PosPaymentResponse> cancel(@PathVariable Long id,Principal p){return ResponseEntity.ok(service.cancel(p.getName(),id));}
 @GetMapping("/terminals/{terminalCode}/transactions") public ResponseEntity<List<PosPaymentResponse>> terminalHistory(@PathVariable String terminalCode,Principal p){return ResponseEntity.ok(service.terminalHistory(p.getName(),terminalCode));}
 @GetMapping("/transactions") public ResponseEntity<List<PosPaymentResponse>> history(Principal p){return ResponseEntity.ok(service.merchantHistory(p.getName()));}
}
