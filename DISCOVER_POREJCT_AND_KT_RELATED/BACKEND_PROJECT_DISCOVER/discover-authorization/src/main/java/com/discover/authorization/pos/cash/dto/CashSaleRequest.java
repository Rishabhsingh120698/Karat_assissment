package com.discover.authorization.pos.cash.dto;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;
public class CashSaleRequest {
 @NotBlank @Size(max=100) private String transactionReference;
 @NotBlank @Size(max=40) private String terminalCode;
 @NotNull @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) private BigDecimal saleAmount;
 @NotNull @DecimalMin(value="0.01") @Digits(integer=17,fraction=2) private BigDecimal amountTendered;
 @NotBlank @Pattern(regexp="[A-Z]{3}") private String currencyCode;
 public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;}
 public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;}
 public BigDecimal getSaleAmount(){return saleAmount;} public void setSaleAmount(BigDecimal v){saleAmount=v;}
 public BigDecimal getAmountTendered(){return amountTendered;} public void setAmountTendered(BigDecimal v){amountTendered=v;}
 public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
}
