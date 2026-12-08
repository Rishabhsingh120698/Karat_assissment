package com.discover.authorization.alerts.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="customer_alert_preferences", uniqueConstraints=@UniqueConstraint(name="uk_alert_pref_user_event",columnNames={"username","event_type"}))
public class CustomerAlertPreference {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="preference_id") private Long preferenceId;
 @Column(name="username",nullable=false,length=80) private String username;
 @Column(name="event_type",nullable=false,length=60) private String eventType;
 @Column(name="enabled",nullable=false) private boolean enabled;
 @Enumerated(EnumType.STRING) @Column(name="preferred_channel",nullable=false,length=30) private AlertChannel preferredChannel;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 public CustomerAlertPreference(){}
 @PrePersist @PreUpdate void touch(){updatedAt=LocalDateTime.now();}
 public Long getPreferenceId(){return preferenceId;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getEventType(){return eventType;} public void setEventType(String v){eventType=v;}
 public boolean isEnabled(){return enabled;} public void setEnabled(boolean v){enabled=v;}
 public AlertChannel getPreferredChannel(){return preferredChannel;} public void setPreferredChannel(AlertChannel v){preferredChannel=v;}
 public LocalDateTime getUpdatedAt(){return updatedAt;}
}
