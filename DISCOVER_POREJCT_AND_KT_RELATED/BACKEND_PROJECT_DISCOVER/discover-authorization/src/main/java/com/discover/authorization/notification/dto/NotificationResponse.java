package com.discover.authorization.notification.dto;

import java.time.LocalDateTime;
import com.discover.authorization.notification.entity.NotificationRecord;

public class NotificationResponse {
 private Long notificationId;
 private String recipientUsername,eventType,title,message,referenceType,referenceId,channel,status,createdBy;
 private LocalDateTime createdAt,readAt;
 public NotificationResponse(NotificationRecord n){notificationId=n.getNotificationId();recipientUsername=n.getRecipientUsername();eventType=n.getEventType();title=n.getTitle();message=n.getMessage();referenceType=n.getReferenceType();referenceId=n.getReferenceId();channel=n.getChannel().name();status=n.getStatus().name();createdBy=n.getCreatedBy();createdAt=n.getCreatedAt();readAt=n.getReadAt();}
 public Long getNotificationId(){return notificationId;} public String getRecipientUsername(){return recipientUsername;}
 public String getEventType(){return eventType;} public String getTitle(){return title;} public String getMessage(){return message;}
 public String getReferenceType(){return referenceType;} public String getReferenceId(){return referenceId;}
 public String getChannel(){return channel;} public String getStatus(){return status;} public String getCreatedBy(){return createdBy;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getReadAt(){return readAt;}
}
