package com.discover.authorization.review.dto;
import java.time.LocalDateTime;
import com.discover.authorization.review.entity.ReviewCase;
public class ReviewCaseResponse {
 private Long reviewCaseId,riskAssessmentId; private String transactionReference,assignedToUsername,status,resolutionNote;
 private LocalDateTime createdAt,updatedAt,resolvedAt;
 public ReviewCaseResponse(ReviewCase c){reviewCaseId=c.getReviewCaseId();riskAssessmentId=c.getRiskAssessmentId();transactionReference=c.getTransactionReference();assignedToUsername=c.getAssignedToUsername();status=c.getStatus().name();resolutionNote=c.getResolutionNote();createdAt=c.getCreatedAt();updatedAt=c.getUpdatedAt();resolvedAt=c.getResolvedAt();}
 public Long getReviewCaseId(){return reviewCaseId;} public Long getRiskAssessmentId(){return riskAssessmentId;}
 public String getTransactionReference(){return transactionReference;} public String getAssignedToUsername(){return assignedToUsername;}
 public String getStatus(){return status;} public String getResolutionNote(){return resolutionNote;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;} public LocalDateTime getResolvedAt(){return resolvedAt;}
}
