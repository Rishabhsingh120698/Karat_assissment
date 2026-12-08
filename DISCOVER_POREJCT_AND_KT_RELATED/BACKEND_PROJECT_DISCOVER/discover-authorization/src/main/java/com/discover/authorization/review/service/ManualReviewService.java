package com.discover.authorization.review.service;

import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.discover.authorization.risk.entity.RiskAssessment;
import com.discover.authorization.risk.entity.RiskDecision;
import com.discover.authorization.risk.repository.RiskAssessmentRepository;
import com.discover.authorization.review.dto.*;
import com.discover.authorization.review.entity.*;
import com.discover.authorization.review.repository.*;
import com.discover.authorization.security.entity.AppUser;
import com.discover.authorization.security.repository.AppUserRepository;

@Service
public class ManualReviewService {
 private final RiskAssessmentRepository risks; private final ReviewCaseRepository cases;
 private final ReviewNoteRepository notes; private final ReviewEvidenceRepository evidence;
 private final ReviewAuditRepository audits; private final AppUserRepository users;
 public ManualReviewService(RiskAssessmentRepository risks,ReviewCaseRepository cases,ReviewNoteRepository notes,
  ReviewEvidenceRepository evidence,ReviewAuditRepository audits,AppUserRepository users){
  this.risks=risks;this.cases=cases;this.notes=notes;this.evidence=evidence;this.audits=audits;this.users=users;
 }
 @Transactional(readOnly=true)
 public Page<RiskAssessment> queue(Pageable p){return risks.findByRiskDecisionOrderByAssessedAtDesc(RiskDecision.REVIEW,p);}
 @Transactional
 public ReviewCaseResponse createFromRisk(Long riskId,String actor){
  RiskAssessment risk=risks.findById(riskId).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Risk assessment not found"));
  if(risk.getRiskDecision()!=RiskDecision.REVIEW)throw new ResponseStatusException(HttpStatus.CONFLICT,"Only REVIEW risk assessments can create manual review cases");
  if(cases.findByRiskAssessmentId(riskId).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"A review case already exists for this risk assessment");
  ReviewCase c=new ReviewCase();c.setRiskAssessmentId(riskId);c.setTransactionReference(risk.getTransactionReference());c.setStatus(ReviewCaseStatus.OPEN);
  c=cases.save(c);audit(c.getReviewCaseId(),"CASE_CREATED",actor,"Created from risk assessment "+riskId);return new ReviewCaseResponse(c);
 }
 @Transactional
 public ReviewCaseResponse assign(Long id,String username,String actor){
  ReviewCase c=getCase(id);ensureOpen(c);
  AppUser user=users.findByUsername(username).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Assignee not found"));
  String role=user.getRole().name();
  if(!user.isEnabled()||!("OPERATIONS".equals(role)||"ADMIN".equals(role)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Assignee must be an enabled OPERATIONS or ADMIN user");
  c.setAssignedToUsername(username);if(c.getStatus()==ReviewCaseStatus.OPEN)c.setStatus(ReviewCaseStatus.IN_PROGRESS);
  audit(id,"CASE_ASSIGNED",actor,"Assigned to "+username);return new ReviewCaseResponse(cases.save(c));
 }
 @Transactional
 public ReviewNoteResponse addNote(Long id,String text,String actor){
  ReviewCase c=getCase(id);ensureOpen(c);ReviewNote n=new ReviewNote();n.setReviewCaseId(id);n.setCreatedBy(actor);n.setNoteText(text);
  notes.save(n);audit(id,"NOTE_ADDED",actor,"Investigation note added");return new ReviewNoteResponse(n);
 }
 @Transactional(readOnly=true)
 public List<ReviewNoteResponse> getNotes(Long id){getCase(id);return notes.findByReviewCaseIdOrderByCreatedAtAsc(id).stream().map(ReviewNoteResponse::new).toList();}
 @Transactional
 public ReviewEvidenceResponse addEvidence(Long id,EvidenceRequest request,String actor){
  ReviewCase c=getCase(id);ensureOpen(c);ReviewEvidence e=new ReviewEvidence();e.setReviewCaseId(id);e.setEvidenceType(request.getEvidenceType());
  e.setDescription(request.getDescription());e.setDocumentReference(request.getDocumentReference());e.setSubmittedBy(actor);
  evidence.save(e);audit(id,"EVIDENCE_ADDED",actor,"Evidence reference added: "+request.getEvidenceType());return new ReviewEvidenceResponse(e);
 }
 @Transactional(readOnly=true)
 public List<ReviewEvidenceResponse> getEvidence(Long id){getCase(id);return evidence.findByReviewCaseIdOrderByCreatedAtAsc(id).stream().map(ReviewEvidenceResponse::new).toList();}
 @Transactional
 public ReviewCaseResponse resolve(Long id,String decision,String note,String actor){
  ReviewCase c=getCase(id);ensureOpen(c);
  if(c.getAssignedToUsername()==null)throw new ResponseStatusException(HttpStatus.CONFLICT,"Assign the case before resolving it");
  if(!"APPROVED".equals(decision)&&!"DECLINED".equals(decision))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Decision must be APPROVED or DECLINED");
  c.setStatus("APPROVED".equals(decision)?ReviewCaseStatus.APPROVED:ReviewCaseStatus.DECLINED);
  c.setResolutionNote(note);c.setResolvedAt(LocalDateTime.now());c=cases.save(c);
  audit(id,"CASE_RESOLVED",actor,"Decision: "+decision+"; "+note);return new ReviewCaseResponse(c);
 }
 @Transactional(readOnly=true)
 public ReviewCaseResponse get(Long id){return new ReviewCaseResponse(getCase(id));}
 @Transactional(readOnly=true)
 public Page<ReviewCaseResponse> list(ReviewCaseStatus status,Pageable p){
  Page<ReviewCase> page=status==null?cases.findAllByOrderByCreatedAtDesc(p):cases.findByStatusOrderByCreatedAtAsc(status,p);
  return page.map(ReviewCaseResponse::new);
 }
 @Transactional(readOnly=true)
 public List<ReviewAuditResponse> history(Long id){getCase(id);return audits.findByReviewCaseIdOrderByCreatedAtAsc(id).stream().map(ReviewAuditResponse::new).toList();}
 private ReviewCase getCase(Long id){return cases.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Review case not found"));}
 private void ensureOpen(ReviewCase c){if(c.getStatus()==ReviewCaseStatus.APPROVED||c.getStatus()==ReviewCaseStatus.DECLINED)throw new ResponseStatusException(HttpStatus.CONFLICT,"Review case is already resolved");}
 private void audit(Long id,String action,String actor,String details){ReviewAudit a=new ReviewAudit();a.setReviewCaseId(id);a.setAction(action);a.setPerformedBy(actor);a.setDetails(details);audits.save(a);}
}
