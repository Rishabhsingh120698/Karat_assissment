package com.discover.authorization.merchant.dto;
import jakarta.validation.constraints.*;
public class MerchantRequest {
 @NotBlank @Size(max=40) private String merchantCode;
 @NotBlank @Size(max=150) private String legalName;
 @NotBlank @Size(max=150) private String displayName;
 @NotBlank @Pattern(regexp="\\d{4}") private String mcc;
 public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;}
 public String getLegalName(){return legalName;} public void setLegalName(String v){legalName=v;}
 public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
 public String getMcc(){return mcc;} public void setMcc(String v){mcc=v;}
}