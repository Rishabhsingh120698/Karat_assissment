package com.discover.authorization.merchantportal.dto;
import java.math.BigDecimal;
public class DashboardResponse {
 private final String merchantCode; private final long transactionCount, approvedCount, declinedCount, refundCount, settlementCount;
 private final BigDecimal transactionAmount, refundAmount, grossSettlement, netSettlement;
 public DashboardResponse(String code,long tx,long approved,long declined,BigDecimal amount,long refunds,BigDecimal refundAmount,long settlements,BigDecimal gross,BigDecimal net){merchantCode=code;transactionCount=tx;approvedCount=approved;declinedCount=declined;transactionAmount=amount;refundCount=refunds;this.refundAmount=refundAmount;settlementCount=settlements;grossSettlement=gross;netSettlement=net;}
 public String getMerchantCode(){return merchantCode;} public long getTransactionCount(){return transactionCount;} public long getApprovedCount(){return approvedCount;} public long getDeclinedCount(){return declinedCount;} public BigDecimal getTransactionAmount(){return transactionAmount;} public long getRefundCount(){return refundCount;} public BigDecimal getRefundAmount(){return refundAmount;} public long getSettlementCount(){return settlementCount;} public BigDecimal getGrossSettlement(){return grossSettlement;} public BigDecimal getNetSettlement(){return netSettlement;}
}
