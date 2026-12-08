package com.discover.authorization.notification.dto;
import java.time.LocalDateTime;
import com.discover.authorization.notification.entity.NotificationEventLog;
public class NotificationEventResponse {
 private Long eventLogId; private String eventType,sourceType,sourceId,payloadSummary,publishedBy; private LocalDateTime createdAt;
 public NotificationEventResponse(NotificationEventLog e){eventLogId=e.getEventLogId();eventType=e.getEventType();sourceType=e.getSourceType();sourceId=e.getSourceId();payloadSummary=e.getPayloadSummary();publishedBy=e.getPublishedBy();createdAt=e.getCreatedAt();}
 public Long getEventLogId(){return eventLogId;} public String getEventType(){return eventType;} public String getSourceType(){return sourceType;} public String getSourceId(){return sourceId;} public String getPayloadSummary(){return payloadSummary;} public String getPublishedBy(){return publishedBy;} public LocalDateTime getCreatedAt(){return createdAt;}
}
