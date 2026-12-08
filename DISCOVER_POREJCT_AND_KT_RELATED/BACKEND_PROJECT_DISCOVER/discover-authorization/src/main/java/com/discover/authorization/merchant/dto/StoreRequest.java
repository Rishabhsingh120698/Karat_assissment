package com.discover.authorization.merchant.dto;
import jakarta.validation.constraints.*;
public class StoreRequest {
 @NotBlank private String storeCode; @NotBlank private String storeName; @NotBlank private String addressLine;
 @NotBlank private String city; @NotBlank private String state; @NotBlank @Size(min=2,max=3) private String countryCode;
 public String getStoreCode(){return storeCode;} public void setStoreCode(String v){storeCode=v;}
 public String getStoreName(){return storeName;} public void setStoreName(String v){storeName=v;}
 public String getAddressLine(){return addressLine;} public void setAddressLine(String v){addressLine=v;}
 public String getCity(){return city;} public void setCity(String v){city=v;}
 public String getState(){return state;} public void setState(String v){state=v;}
 public String getCountryCode(){return countryCode;} public void setCountryCode(String v){countryCode=v;}
}