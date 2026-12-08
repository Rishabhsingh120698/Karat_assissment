package com.discover.authorization.dispute.dto;
import java.math.BigDecimal;
public class CreateDisputeRequest {
 private Long authorizationTransactionId; private BigDecimal disputedAmount; private String reasonCode; private String cardholderExplanation; private String currencyCode;
 public Long getAuthorizationTransactionId(){return authorizationTransactionId;} public void setAuthorizationTransactionId(Long v){authorizationTransactionId=v;} public BigDecimal getDisputedAmount(){return disputedAmount;} public void setDisputedAmount(BigDecimal v){disputedAmount=v;} public String getReasonCode(){return reasonCode;} public void setReasonCode(String v){reasonCode=v;} public String getCardholderExplanation(){return cardholderExplanation;} public void setCardholderExplanation(String v){cardholderExplanation=v;} public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
}
