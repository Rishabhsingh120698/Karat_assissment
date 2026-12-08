package com.discover.authorization.dispute.entity;
import java.time.LocalDateTime;
import jakarta.persistence.*;
@Entity @Table(name="dispute_status_history", indexes=@Index(name="idx_dispute_history_case",columnList="dispute_id, changed_at"))
public class DisputeStatusHistory {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="history_id") private Long historyId;
 @Column(name="dispute_id",nullable=false) private Long disputeId;
 @Column(name="from_status",length=30) private String fromStatus;
 @Column(name="to_status",nullable=false,length=30) private String toStatus;
 @Column(name="changed_by",nullable=false,length=50) private String changedBy;
 @Column(length=1000) private String notes;
 @Column(name="changed_at",nullable=false) private LocalDateTime changedAt;
 public DisputeStatusHistory(){} @PrePersist public void beforeInsert(){if(changedAt==null)changedAt=LocalDateTime.now();}
 public Long getHistoryId(){return historyId;} public Long getDisputeId(){return disputeId;} public void setDisputeId(Long v){disputeId=v;} public String getFromStatus(){return fromStatus;} public void setFromStatus(String v){fromStatus=v;} public String getToStatus(){return toStatus;} public void setToStatus(String v){toStatus=v;} public String getChangedBy(){return changedBy;} public void setChangedBy(String v){changedBy=v;} public String getNotes(){return notes;} public void setNotes(String v){notes=v;} public LocalDateTime getChangedAt(){return changedAt;}
}
