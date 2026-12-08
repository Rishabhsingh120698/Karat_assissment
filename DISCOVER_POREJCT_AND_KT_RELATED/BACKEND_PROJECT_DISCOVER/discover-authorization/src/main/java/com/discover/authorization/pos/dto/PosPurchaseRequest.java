package com.discover.authorization.pos.dto;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public class PosPurchaseRequest {
 @NotBlank private String transactionReference;
 @NotBlank private String terminalCode;
 @NotBlank private String cardToken;
 @NotNull @DecimalMin("0.01") private BigDecimal amount;
 @NotBlank @Pattern(regexp="[A-Z]{3}") private String currencyCode;
 public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;}
 public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;}
 public String getCardToken(){return cardToken;} public void setCardToken(String v){cardToken=v;}
 public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
 public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
}
