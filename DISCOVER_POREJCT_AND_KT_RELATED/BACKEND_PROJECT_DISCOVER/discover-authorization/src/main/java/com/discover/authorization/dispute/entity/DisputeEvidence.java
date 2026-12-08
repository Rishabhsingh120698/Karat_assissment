package com.discover.authorization.dispute.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;
@Entity @Table(name="dispute_evidence", indexes=@Index(name="idx_dispute_evidence_case", columnList="dispute_id"))
public class DisputeEvidence {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="evidence_id") private Long evidenceId;
 @Column(name="dispute_id",nullable=false) private Long disputeId;
 @Column(name="submitted_by",nullable=false,length=30) private String submittedBy;
 @Column(name="evidence_type",nullable=false,length=50) private String evidenceType;
 @Column(nullable=false,length=1000) private String description;
 @Column(name="document_reference",length=250) private String documentReference;
 @Column(name="submitted_at",nullable=false) private LocalDateTime submittedAt;
 public DisputeEvidence(){} @PrePersist public void beforeInsert(){if(submittedAt==null)submittedAt=LocalDateTime.now();}
 public Long getEvidenceId(){return evidenceId;} public Long getDisputeId(){return disputeId;} public void setDisputeId(Long v){disputeId=v;}
 public String getSubmittedBy(){return submittedBy;} public void setSubmittedBy(String v){submittedBy=v;} public String getEvidenceType(){return evidenceType;} public void setEvidenceType(String v){evidenceType=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getDocumentReference(){return documentReference;} public void setDocumentReference(String v){documentReference=v;} public LocalDateTime getSubmittedAt(){return submittedAt;}
}
