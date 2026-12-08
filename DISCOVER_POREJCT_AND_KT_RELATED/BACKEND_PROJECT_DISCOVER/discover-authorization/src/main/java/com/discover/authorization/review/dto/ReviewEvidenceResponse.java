package com.discover.authorization.review.dto;
import java.time.LocalDateTime;
import com.discover.authorization.review.entity.ReviewEvidence;
public class ReviewEvidenceResponse {
 private Long id; private String evidenceType,description,documentReference,submittedBy; private LocalDateTime createdAt;
 public ReviewEvidenceResponse(ReviewEvidence e){id=e.getId();evidenceType=e.getEvidenceType();description=e.getDescription();documentReference=e.getDocumentReference();submittedBy=e.getSubmittedBy();createdAt=e.getCreatedAt();}
 public Long getId(){return id;} public String getEvidenceType(){return evidenceType;} public String getDescription(){return description;} public String getDocumentReference(){return documentReference;} public String getSubmittedBy(){return submittedBy;} public LocalDateTime getCreatedAt(){return createdAt;}
}
