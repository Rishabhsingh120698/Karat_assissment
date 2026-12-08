package com.discover.authorization.review.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;
@Entity
@Table(name="manual_review_evidence")
public class ReviewEvidence {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="review_evidence_id") private Long id;
 @Column(name="review_case_id",nullable=false) private Long reviewCaseId;
 @Column(name="evidence_type",nullable=false,length=50) private String evidenceType;
 @Column(name="description",nullable=false,length=1000) private String description;
 @Column(name="document_reference",length=255) private String documentReference;
 @Column(name="submitted_by",nullable=false,length=80) private String submittedBy;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 public ReviewEvidence(){}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getReviewCaseId(){return reviewCaseId;}
 public void setReviewCaseId(Long v){reviewCaseId=v;} public String getEvidenceType(){return evidenceType;}
 public void setEvidenceType(String v){evidenceType=v;} public String getDescription(){return description;}
 public void setDescription(String v){description=v;} public String getDocumentReference(){return documentReference;}
 public void setDocumentReference(String v){documentReference=v;} public String getSubmittedBy(){return submittedBy;}
 public void setSubmittedBy(String v){submittedBy=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}
