package com.discover.authorization.review.dto;
import java.time.LocalDateTime;
import com.discover.authorization.review.entity.ReviewNote;
public class ReviewNoteResponse {
 private Long id; private String createdBy,noteText; private LocalDateTime createdAt;
 public ReviewNoteResponse(ReviewNote n){id=n.getId();createdBy=n.getCreatedBy();noteText=n.getNoteText();createdAt=n.getCreatedAt();}
 public Long getId(){return id;} public String getCreatedBy(){return createdBy;} public String getNoteText(){return noteText;} public LocalDateTime getCreatedAt(){return createdAt;}
}
