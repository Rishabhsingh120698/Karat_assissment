package com.discover.authorization.notification.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="user_notifications", indexes={
 @Index(name="idx_notification_recipient_created",columnList="recipient_username, created_at"),
 @Index(name="idx_notification_recipient_status",columnList="recipient_username, notification_status")
})
public class NotificationRecord {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="notification_id") private Long notificationId;
 @Column(name="recipient_username",nullable=false,length=80) private String recipientUsername;
 @Column(name="event_type",nullable=false,length=60) private String eventType;
 @Column(name="title",nullable=false,length=150) private String title;
 @Column(name="message",nullable=false,length=2000) private String message;
 @Column(name="reference_type",length=60) private String referenceType;
 @Column(name="reference_id",length=100) private String referenceId;
 @Enumerated(EnumType.STRING) @Column(name="channel",nullable=false,length=30) private NotificationChannel channel;
 @Enumerated(EnumType.STRING) @Column(name="notification_status",nullable=false,length=20) private NotificationStatus status;
 @Column(name="created_by",nullable=false,length=80) private String createdBy;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 @Column(name="read_at") private LocalDateTime readAt;
 public NotificationRecord(){}
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();if(status==null)status=NotificationStatus.UNREAD;if(channel==null)channel=NotificationChannel.IN_APP;}
 public Long getNotificationId(){return notificationId;}
 public String getRecipientUsername(){return recipientUsername;} public void setRecipientUsername(String v){recipientUsername=v;}
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
 public String getReferenceType(){return referenceType;} public void setReferenceType(String v){referenceType=v;}
 public String getReferenceId(){return referenceId;} public void setReferenceId(String v){referenceId=v;}
 public NotificationChannel getChannel(){return channel;} public void setChannel(NotificationChannel v){channel=v;}
 public NotificationStatus getStatus(){return status;} public void setStatus(NotificationStatus v){status=v;}
 public String getCreatedBy(){return createdBy;} public void setCreatedBy(String v){createdBy=v;}
 public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getReadAt(){return readAt;} public void setReadAt(LocalDateTime v){readAt=v;}
}
