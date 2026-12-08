package com.discover.authorization.alerts.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="alert_templates",uniqueConstraints=@UniqueConstraint(name="uk_alert_template_event_channel",columnNames={"event_type","channel"}))
public class AlertTemplate {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="template_id") private Long templateId;
 @Column(name="event_type",nullable=false,length=60) private String eventType;
 @Enumerated(EnumType.STRING) @Column(name="channel",nullable=false,length=30) private AlertChannel channel;
 @Column(name="title_template",nullable=false,length=150) private String titleTemplate;
 @Column(name="message_template",nullable=false,length=2000) private String messageTemplate;
 @Column(name="active",nullable=false) private boolean active=true;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 public AlertTemplate(){}
 @PrePersist @PreUpdate void touch(){updatedAt=LocalDateTime.now();}
 public Long getTemplateId(){return templateId;} public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public AlertChannel getChannel(){return channel;} public void setChannel(AlertChannel v){channel=v;}
 public String getTitleTemplate(){return titleTemplate;} public void setTitleTemplate(String v){titleTemplate=v;}
 public String getMessageTemplate(){return messageTemplate;} public void setMessageTemplate(String v){messageTemplate=v;}
 public boolean isActive(){return active;} public void setActive(boolean v){active=v;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
