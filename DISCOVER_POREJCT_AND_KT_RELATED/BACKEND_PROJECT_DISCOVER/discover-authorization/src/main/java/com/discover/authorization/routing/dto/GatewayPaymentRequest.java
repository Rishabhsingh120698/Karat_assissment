package com.discover.authorization.routing.dto;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
public class GatewayPaymentRequest {
 @NotBlank private String transactionReference;
 @NotBlank private String merchantCode;
 @NotBlank private String terminalCode;
 @NotBlank private String cardToken;
 @NotNull @DecimalMin("0.01") private BigDecimal amount;
 @NotBlank @Pattern(regexp="[A-Z]{3}") private String currencyCode;
 @NotBlank @Pattern(regexp="\\d{4}") private String mcc;
 public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;}
 public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;}
 public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;}
 public String getCardToken(){return cardToken;} public void setCardToken(String v){cardToken=v;}
 public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
 public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
 public String getMcc(){return mcc;} public void setMcc(String v){mcc=v;}
}
