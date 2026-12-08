package com.discover.authorization.review.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="manual_review_cases",
       uniqueConstraints=@UniqueConstraint(name="uk_review_risk_assessment", columnNames="risk_assessment_id"),
       indexes=@Index(name="idx_review_status_created", columnList="case_status, created_at"))
public class ReviewCase {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    @Column(name="review_case_id") private Long reviewCaseId;
    @Column(name="risk_assessment_id", nullable=false) private Long riskAssessmentId;
    @Column(name="transaction_reference", nullable=false, length=100) private String transactionReference;
    @Column(name="assigned_to_username", length=80) private String assignedToUsername;
    @Enumerated(EnumType.STRING) @Column(name="case_status", nullable=false, length=20) private ReviewCaseStatus status;
    @Column(name="resolution_note", length=1000) private String resolutionNote;
    @Column(name="created_at", nullable=false) private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false) private LocalDateTime updatedAt;
    @Column(name="resolved_at") private LocalDateTime resolvedAt;
    public ReviewCase() {}
    @PrePersist void onCreate(){ LocalDateTime now=LocalDateTime.now(); if(createdAt==null)createdAt=now; if(updatedAt==null)updatedAt=now; if(status==null)status=ReviewCaseStatus.OPEN; }
    @PreUpdate void onUpdate(){updatedAt=LocalDateTime.now();}
    public Long getReviewCaseId(){return reviewCaseId;} public Long getRiskAssessmentId(){return riskAssessmentId;}
    public void setRiskAssessmentId(Long v){riskAssessmentId=v;}
    public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;}
    public String getAssignedToUsername(){return assignedToUsername;} public void setAssignedToUsername(String v){assignedToUsername=v;}
    public ReviewCaseStatus getStatus(){return status;} public void setStatus(ReviewCaseStatus v){status=v;}
    public String getResolutionNote(){return resolutionNote;} public void setResolutionNote(String v){resolutionNote=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
    public LocalDateTime getResolvedAt(){return resolvedAt;} public void setResolvedAt(LocalDateTime v){resolvedAt=v;}
}
