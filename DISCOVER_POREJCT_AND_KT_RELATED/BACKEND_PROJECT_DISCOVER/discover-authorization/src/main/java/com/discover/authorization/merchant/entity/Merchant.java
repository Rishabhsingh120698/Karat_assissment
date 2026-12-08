package com.discover.authorization.merchant.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="merchants")
public class Merchant {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long merchantId;
 @Column(nullable=false,unique=true,length=40) private String merchantCode;
 @Column(nullable=false,length=150) private String legalName;
 @Column(nullable=false,length=150) private String displayName;
 @Column(nullable=false,length=4) private String mcc;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 private LocalDateTime createdAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();}
 public Long getMerchantId(){return merchantId;} public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;}
 public String getLegalName(){return legalName;} public void setLegalName(String v){legalName=v;}
 public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
 public String getMcc(){return mcc;} public void setMcc(String v){mcc=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}