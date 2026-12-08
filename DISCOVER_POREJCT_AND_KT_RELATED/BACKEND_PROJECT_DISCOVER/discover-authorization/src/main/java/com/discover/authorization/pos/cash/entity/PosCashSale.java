package com.discover.authorization.pos.cash.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name="pos_cash_sales", uniqueConstraints=@UniqueConstraint(name="uk_pos_cash_sale_reference", columnNames="transaction_reference"))
public class PosCashSale {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="cash_sale_id") private Long cashSaleId;
 @Column(name="transaction_reference",nullable=false,length=100,unique=true) private String transactionReference;
 @Column(name="shift_id",nullable=false) private Long shiftId;
 @Column(name="merchant_code",nullable=false,length=40) private String merchantCode;
 @Column(name="terminal_code",nullable=false,length=40) private String terminalCode;
 @Column(nullable=false,length=80) private String username;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal saleAmount;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal amountTendered;
 @Column(nullable=false,precision=19,scale=2) private BigDecimal changeDue;
 @Column(nullable=false,length=3) private String currencyCode;
 @Column(nullable=false,length=20) private String status;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();if(status==null)status="COMPLETED";}
 public Long getCashSaleId(){return cashSaleId;} public String getTransactionReference(){return transactionReference;} public void setTransactionReference(String v){transactionReference=v;}
 public Long getShiftId(){return shiftId;} public void setShiftId(Long v){shiftId=v;} public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;}
 public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
 public BigDecimal getSaleAmount(){return saleAmount;} public void setSaleAmount(BigDecimal v){saleAmount=v;} public BigDecimal getAmountTendered(){return amountTendered;} public void setAmountTendered(BigDecimal v){amountTendered=v;}
 public BigDecimal getChangeDue(){return changeDue;} public void setChangeDue(BigDecimal v){changeDue=v;} public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
 public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;}
}
