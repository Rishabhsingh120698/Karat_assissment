package com.discover.authorization.routing.dto;
import jakarta.validation.constraints.NotBlank;
public class AcquirerRequest {
 @NotBlank private String acquirerCode; @NotBlank private String acquirerName;
 public String getAcquirerCode(){return acquirerCode;} public void setAcquirerCode(String v){acquirerCode=v;}
 public String getAcquirerName(){return acquirerName;} public void setAcquirerName(String v){acquirerName=v;}
}
