package com.discover.authorization.review.dto;
import java.time.LocalDateTime;
import com.discover.authorization.review.entity.ReviewAudit;
public class ReviewAuditResponse {
 private Long id; private String action,performedBy,details; private LocalDateTime createdAt;
 public ReviewAuditResponse(ReviewAudit a){id=a.getId();action=a.getAction();performedBy=a.getPerformedBy();details=a.getDetails();createdAt=a.getCreatedAt();}
 public Long getId(){return id;} public String getAction(){return action;} public String getPerformedBy(){return performedBy;} public String getDetails(){return details;} public LocalDateTime getCreatedAt(){return createdAt;}
}
