package com.discover.authorization.alerts.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class TemplateRequest {
 @NotBlank @Size(max=60) private String eventType;
 @NotBlank private String channel;
 @NotBlank @Size(max=150) private String titleTemplate;
 @NotBlank @Size(max=2000) private String messageTemplate;
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public String getChannel(){return channel;} public void setChannel(String v){channel=v;}
 public String getTitleTemplate(){return titleTemplate;} public void setTitleTemplate(String v){titleTemplate=v;}
 public String getMessageTemplate(){return messageTemplate;} public void setMessageTemplate(String v){messageTemplate=v;}
}
