package com.discover.authorization.alerts.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
public class PreferenceRequest {
 @NotBlank @Size(max=60) private String eventType;
 private boolean enabled;
 @NotNull private String preferredChannel;
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
 public String getPreferredChannel(){return preferredChannel;} public void setPreferredChannel(String v){preferredChannel=v;}
}
