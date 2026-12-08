package com.discover.authorization.notification.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="notification_event_log",indexes=@Index(name="idx_notification_event_created",columnList="event_type, created_at"))
public class NotificationEventLog {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="event_log_id") private Long eventLogId;
 @Column(name="event_type",nullable=false,length=60) private String eventType;
 @Column(name="source_type",length=60) private String sourceType;
 @Column(name="source_id",length=100) private String sourceId;
 @Column(name="payload_summary",length=2000) private String payloadSummary;
 @Column(name="published_by",nullable=false,length=80) private String publishedBy;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 public NotificationEventLog(){}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
 public Long getEventLogId(){return eventLogId;}
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public String getSourceType(){return sourceType;} public void setSourceType(String v){sourceType=v;}
 public String getSourceId(){return sourceId;} public void setSourceId(String v){sourceId=v;}
 public String getPayloadSummary(){return payloadSummary;} public void setPayloadSummary(String v){payloadSummary=v;}
 public String getPublishedBy(){return publishedBy;} public void setPublishedBy(String v){publishedBy=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
