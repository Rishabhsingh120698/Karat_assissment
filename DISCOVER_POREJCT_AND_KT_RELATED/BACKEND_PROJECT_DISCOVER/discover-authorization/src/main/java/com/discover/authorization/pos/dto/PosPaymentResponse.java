package com.discover.authorization.pos.dto;
import java.math.BigDecimal; import java.time.LocalDateTime;
public class PosPaymentResponse {
 private Long posPaymentId,authorizationTransactionId,holdId; private String transactionReference,merchantCode,terminalCode,status,message,currencyCode; private BigDecimal amount; private LocalDateTime createdAt;
 public PosPaymentResponse(Long id,String ref,String merchant,String terminal,Long auth,Long hold,BigDecimal amount,String currency,String status,String message,LocalDateTime created){this.posPaymentId=id;this.transactionReference=ref;this.merchantCode=merchant;this.terminalCode=terminal;this.authorizationTransactionId=auth;this.holdId=hold;this.amount=amount;this.currencyCode=currency;this.status=status;this.message=message;this.createdAt=created;}
 public Long getPosPaymentId(){return posPaymentId;} public Long getAuthorizationTransactionId(){return authorizationTransactionId;} public Long getHoldId(){return holdId;} public String getTransactionReference(){return transactionReference;} public String getMerchantCode(){return merchantCode;} public String getTerminalCode(){return terminalCode;} public String getStatus(){return status;} public String getMessage(){return message;} public String getCurrencyCode(){return currencyCode;} public BigDecimal getAmount(){return amount;} public LocalDateTime getCreatedAt(){return createdAt;}
}
