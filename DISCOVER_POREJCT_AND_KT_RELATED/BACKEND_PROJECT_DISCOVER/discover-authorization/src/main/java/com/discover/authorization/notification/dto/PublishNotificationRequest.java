package com.discover.authorization.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PublishNotificationRequest {
 @NotBlank @Size(max=80) private String recipientUsername;
 @NotBlank @Size(max=60) private String eventType;
 @NotBlank @Size(max=150) private String title;
 @NotBlank @Size(max=2000) private String message;
 @Size(max=60) private String referenceType;
 @Size(max=100) private String referenceId;
 private String channel="IN_APP";
 public String getRecipientUsername(){return recipientUsername;} public void setRecipientUsername(String v){recipientUsername=v;}
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
 public String getReferenceType(){return referenceType;} public void setReferenceType(String v){referenceType=v;}
 public String getReferenceId(){return referenceId;} public void setReferenceId(String v){referenceId=v;}
 public String getChannel(){return channel;} public void setChannel(String v){channel=v;}
}
