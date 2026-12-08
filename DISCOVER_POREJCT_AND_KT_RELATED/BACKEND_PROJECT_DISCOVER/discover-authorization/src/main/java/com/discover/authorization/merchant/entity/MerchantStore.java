package com.discover.authorization.merchant.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="merchant_stores")
public class MerchantStore {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long storeId;
 @Column(nullable=false,unique=true,length=40) private String storeCode;
 @Column(nullable=false,length=120) private String storeName;
 @Column(nullable=false,length=200) private String addressLine;
 @Column(nullable=false,length=80) private String city;
 @Column(nullable=false,length=80) private String state;
 @Column(nullable=false,length=3) private String countryCode;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="merchant_id",nullable=false) private Merchant merchant;
 private LocalDateTime createdAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();}
 public Long getStoreId(){return storeId;} public String getStoreCode(){return storeCode;} public void setStoreCode(String v){storeCode=v;}
 public String getStoreName(){return storeName;} public void setStoreName(String v){storeName=v;}
 public String getAddressLine(){return addressLine;} public void setAddressLine(String v){addressLine=v;}
 public String getCity(){return city;} public void setCity(String v){city=v;}
 public String getState(){return state;} public void setState(String v){state=v;}
 public String getCountryCode(){return countryCode;} public void setCountryCode(String v){countryCode=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Merchant getMerchant(){return merchant;} public void setMerchant(Merchant v){merchant=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}