package com.discover.authorization.review.controller;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.discover.authorization.risk.entity.RiskAssessment;
import com.discover.authorization.review.dto.*;
import com.discover.authorization.review.entity.ReviewCaseStatus;
import com.discover.authorization.review.service.ManualReviewService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/operations/reviews")
@Validated
public class ManualReviewController {
 private final ManualReviewService service;
 public ManualReviewController(ManualReviewService service){this.service=service;}
 @GetMapping("/queue") public ResponseEntity<Page<RiskAssessment>> queue(
  @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
  validatePage(page,size);return ResponseEntity.ok(service.queue(PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"assessedAt"))));
 }
 @PostMapping("/from-risk/{riskAssessmentId}") public ResponseEntity<ReviewCaseResponse> create(
  @PathVariable Long riskAssessmentId,Authentication auth){return ResponseEntity.status(HttpStatus.CREATED).body(service.createFromRisk(riskAssessmentId,auth.getName()));}
 @GetMapping public ResponseEntity<Page<ReviewCaseResponse>> list(
  @RequestParam(required=false) ReviewCaseStatus status,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
  validatePage(page,size);return ResponseEntity.ok(service.list(status,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"))));
 }
 @GetMapping("/{id}") public ResponseEntity<ReviewCaseResponse> get(@PathVariable Long id){return ResponseEntity.ok(service.get(id));}
 @PostMapping("/{id}/assign") public ResponseEntity<ReviewCaseResponse> assign(@PathVariable Long id,@Valid @RequestBody AssignReviewRequest r,Authentication a){return ResponseEntity.ok(service.assign(id,r.getUsername(),a.getName()));}
 @PostMapping("/{id}/notes") public ResponseEntity<ReviewNoteResponse> note(@PathVariable Long id,@Valid @RequestBody ReviewTextRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(service.addNote(id,r.getText(),a.getName()));}
 @GetMapping("/{id}/notes") public ResponseEntity<List<ReviewNoteResponse>> notes(@PathVariable Long id){return ResponseEntity.ok(service.getNotes(id));}
 @PostMapping("/{id}/evidence") public ResponseEntity<ReviewEvidenceResponse> evidence(@PathVariable Long id,@Valid @RequestBody EvidenceRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(service.addEvidence(id,r,a.getName()));}
 @GetMapping("/{id}/evidence") public ResponseEntity<List<ReviewEvidenceResponse>> evidence(@PathVariable Long id){return ResponseEntity.ok(service.getEvidence(id));}
 @PostMapping("/{id}/resolve") public ResponseEntity<ReviewCaseResponse> resolve(@PathVariable Long id,@RequestBody ReviewTextRequest r,@RequestParam String decision,Authentication a){return ResponseEntity.ok(service.resolve(id,decision,r.getText(),a.getName()));}
 @GetMapping("/{id}/history") public ResponseEntity<List<ReviewAuditResponse>> history(@PathVariable Long id){return ResponseEntity.ok(service.history(id));}
 private void validatePage(int p,int s){if(p<0||s<1||s>100)throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");}
}
