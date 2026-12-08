package com.discover.authorization.merchantportal.dto;
import java.time.LocalDateTime;
public class MerchantProfileResponse {
 private final Long merchantId; private final String merchantCode, legalName, displayName, mcc, status; private final LocalDateTime createdAt;
 public MerchantProfileResponse(Long id,String code,String legal,String display,String mcc,String status,LocalDateTime created){merchantId=id;merchantCode=code;legalName=legal;displayName=display;this.mcc=mcc;this.status=status;createdAt=created;}
 public Long getMerchantId(){return merchantId;} public String getMerchantCode(){return merchantCode;} public String getLegalName(){return legalName;} public String getDisplayName(){return displayName;} public String getMcc(){return mcc;} public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
}
