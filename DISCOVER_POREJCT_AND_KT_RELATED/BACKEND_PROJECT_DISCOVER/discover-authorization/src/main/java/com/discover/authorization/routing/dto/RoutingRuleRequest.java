package com.discover.authorization.routing.dto;
import jakarta.validation.constraints.*;
public class RoutingRuleRequest {
 @NotBlank private String ruleCode;
 @NotBlank @Pattern(regexp="\\d{4}") private String mcc;
 @NotBlank @Pattern(regexp="[A-Z]{3}") private String currencyCode;
 @NotNull private Long acquirerId; @NotNull private Long networkId;
 @NotNull @Min(1) private Integer priority;
 public String getRuleCode(){return ruleCode;} public void setRuleCode(String v){ruleCode=v;}
 public String getMcc(){return mcc;} public void setMcc(String v){mcc=v;}
 public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
 public Long getAcquirerId(){return acquirerId;} public void setAcquirerId(Long v){acquirerId=v;}
 public Long getNetworkId(){return networkId;} public void setNetworkId(Long v){networkId=v;}
 public Integer getPriority(){return priority;} public void setPriority(Integer v){priority=v;}
}
