package com.discover.authorization.merchant.dto;
import jakarta.validation.constraints.Pattern;
public class StatusRequest {
 @Pattern(regexp="ACTIVE|INACTIVE|SUSPENDED") private String status;
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}