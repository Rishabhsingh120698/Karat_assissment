package com.discover.authorization.routing.dto;
import jakarta.validation.constraints.NotBlank;
public class NetworkRequest {
 @NotBlank private String networkCode; @NotBlank private String networkName;
 public String getNetworkCode(){return networkCode;} public void setNetworkCode(String v){networkCode=v;}
 public String getNetworkName(){return networkName;} public void setNetworkName(String v){networkName=v;}
}
