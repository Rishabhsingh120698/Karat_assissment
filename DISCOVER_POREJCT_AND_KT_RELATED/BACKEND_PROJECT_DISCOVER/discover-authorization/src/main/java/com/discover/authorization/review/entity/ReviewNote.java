package com.discover.authorization.review.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;
@Entity
@Table(name="manual_review_notes")
public class ReviewNote {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="review_note_id") private Long id;
 @Column(name="review_case_id",nullable=false) private Long reviewCaseId;
 @Column(name="created_by",nullable=false,length=80) private String createdBy;
 @Column(name="note_text",nullable=false,length=2000) private String noteText;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 public ReviewNote(){}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getId(){return id;} public Long getReviewCaseId(){return reviewCaseId;}
 public void setReviewCaseId(Long v){reviewCaseId=v;} public String getCreatedBy(){return createdBy;}
 public void setCreatedBy(String v){createdBy=v;} public String getNoteText(){return noteText;}
 public void setNoteText(String v){noteText=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}
