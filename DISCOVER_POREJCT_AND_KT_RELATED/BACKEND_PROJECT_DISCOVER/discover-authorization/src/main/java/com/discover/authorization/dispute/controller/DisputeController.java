package com.discover.authorization.dispute.controller;
import java.util.List; import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*;
import com.discover.authorization.dispute.dto.*; import com.discover.authorization.dispute.entity.*; import com.discover.authorization.dispute.service.DisputeService;
@RestController @RequestMapping("/api/disputes")
public class DisputeController {
 private final DisputeService service; public DisputeController(DisputeService s){service=s;}
 @PostMapping public org.springframework.http.ResponseEntity<DisputeCase> create(@RequestBody CreateDisputeRequest r){return org.springframework.http.ResponseEntity.status(HttpStatus.CREATED).body(service.create(r));}
 @GetMapping public List<DisputeCase> all(){return service.all();}
 @GetMapping("/{id}") public DisputeCase get(@PathVariable Long id){return service.get(id);}
 @PostMapping("/{id}/evidence") public org.springframework.http.ResponseEntity<DisputeEvidence> evidence(@PathVariable Long id,@RequestBody AddEvidenceRequest r){return org.springframework.http.ResponseEntity.status(HttpStatus.CREATED).body(service.addEvidence(id,r));}
 @GetMapping("/{id}/evidence") public List<DisputeEvidence> evidenceList(@PathVariable Long id){return service.evidence(id);}
 @PostMapping("/{id}/submit-evidence") public DisputeCase submit(@PathVariable Long id,@RequestBody(required=false) DisputeActionRequest r){return service.submitEvidence(id,r);}
 @PostMapping("/{id}/start-review") public DisputeCase review(@PathVariable Long id,@RequestBody(required=false) DisputeActionRequest r){return service.startReview(id,r);}
 @PostMapping("/{id}/resolve") public DisputeCase resolve(@PathVariable Long id,@RequestBody ResolveDisputeRequest r){return service.resolve(id,r);}
 @GetMapping("/{id}/history") public List<DisputeStatusHistory> history(@PathVariable Long id){return service.history(id);}
 @GetMapping("/{id}/chargeback") public Chargeback chargeback(@PathVariable Long id){return service.chargeback(id);}
}
