package com.discover.authorization.routing.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="acquirers")
public class Acquirer {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long acquirerId;
 @Column(nullable=false,unique=true,length=40) private String acquirerCode;
 @Column(nullable=false,length=120) private String acquirerName;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 private LocalDateTime createdAt;
 @PrePersist void onCreate(){createdAt=LocalDateTime.now();}
 public Long getAcquirerId(){return acquirerId;} public String getAcquirerCode(){return acquirerCode;} public void setAcquirerCode(String v){acquirerCode=v;}
 public String getAcquirerName(){return acquirerName;} public void setAcquirerName(String v){acquirerName=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}
