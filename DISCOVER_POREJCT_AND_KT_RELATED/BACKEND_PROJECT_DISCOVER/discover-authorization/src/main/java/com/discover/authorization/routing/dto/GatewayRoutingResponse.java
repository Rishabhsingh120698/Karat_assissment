package com.discover.authorization.routing.dto;
public class GatewayRoutingResponse {
 private String transactionReference,merchantCode,terminalCode,acquirerCode,networkCode,routingStatus,message;
 private Long routingRuleId;
 public GatewayRoutingResponse(String ref,String merchant,String terminal,String acquirer,String network,Long rule,String status,String message){
  this.transactionReference=ref;this.merchantCode=merchant;this.terminalCode=terminal;this.acquirerCode=acquirer;this.networkCode=network;this.routingRuleId=rule;this.routingStatus=status;this.message=message;
 }
 public String getTransactionReference(){return transactionReference;} public String getMerchantCode(){return merchantCode;}
 public String getTerminalCode(){return terminalCode;} public String getAcquirerCode(){return acquirerCode;}
 public String getNetworkCode(){return networkCode;} public Long getRoutingRuleId(){return routingRuleId;}
 public String getRoutingStatus(){return routingStatus;} public String getMessage(){return message;}
}
