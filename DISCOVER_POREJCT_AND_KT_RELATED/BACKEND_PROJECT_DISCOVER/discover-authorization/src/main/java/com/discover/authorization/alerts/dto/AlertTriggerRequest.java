package com.discover.authorization.alerts.dto;
import java.util.Map;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
public class AlertTriggerRequest {
 @NotBlank @Size(max=80) private String recipientUsername;
 @NotBlank @Size(max=60) private String eventType;
 @NotNull private Map<String,String> values;
 @Size(max=60) private String referenceType;
 @Size(max=100) private String referenceId;
 public String getRecipientUsername(){return recipientUsername;} public void setRecipientUsername(String v){recipientUsername=v;}
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public Map<String,String> getValues(){return values;} public void setValues(Map<String,String> v){values=v;}
 public String getReferenceType(){return referenceType;} public void setReferenceType(String v){referenceType=v;}
 public String getReferenceId(){return referenceId;} public void setReferenceId(String v){referenceId=v;}
}
