package com.discover.authorization.review.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;
@Entity
@Table(name="manual_review_audit")
public class ReviewAudit {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="review_audit_id") private Long id;
 @Column(name="review_case_id",nullable=false) private Long reviewCaseId;
 @Column(name="action",nullable=false,length=50) private String action;
 @Column(name="performed_by",nullable=false,length=80) private String performedBy;
 @Column(name="details",length=1500) private String details;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 public ReviewAudit(){}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getReviewCaseId(){return reviewCaseId;}
 public void setReviewCaseId(Long v){reviewCaseId=v;} public String getAction(){return action;}
 public void setAction(String v){action=v;} public String getPerformedBy(){return performedBy;}
 public void setPerformedBy(String v){performedBy=v;} public String getDetails(){return details;}
 public void setDetails(String v){details=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}
