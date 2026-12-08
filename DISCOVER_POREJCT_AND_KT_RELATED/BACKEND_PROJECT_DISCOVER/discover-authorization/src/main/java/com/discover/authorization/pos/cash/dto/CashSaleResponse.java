package com.discover.authorization.pos.cash.dto;
import java.math.BigDecimal; import java.time.LocalDateTime;
public class CashSaleResponse {
 private Long cashSaleId,shiftId; private String transactionReference,merchantCode,terminalCode,username,currencyCode,status; private BigDecimal saleAmount,amountTendered,changeDue; private LocalDateTime createdAt;
 public Long getCashSaleId(){return cashSaleId;} public void setCashSaleId(Long v){cashSaleId=v;} public Long getShiftId(){return shiftId;} public void setShiftId(Long v){shiftId=v;}
 public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;} public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;}
 public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public BigDecimal getSaleAmount(){return saleAmount;} public void setSaleAmount(BigDecimal v){saleAmount=v;} public BigDecimal getAmountTendered(){return amountTendered;} public void setAmountTendered(BigDecimal v){amountTendered=v;}
 public BigDecimal getChangeDue(){return changeDue;} public void setChangeDue(BigDecimal v){changeDue=v;} public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
