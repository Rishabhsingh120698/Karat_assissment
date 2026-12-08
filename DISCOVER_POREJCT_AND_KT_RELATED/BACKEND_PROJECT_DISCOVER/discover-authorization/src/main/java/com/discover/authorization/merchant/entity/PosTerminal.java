package com.discover.authorization.merchant.entity;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="pos_terminals")
public class PosTerminal {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long terminalId;
 @Column(nullable=false,unique=true,length=40) private String terminalCode;
 @Column(nullable=false,length=100) private String terminalName;
 @Column(nullable=false,length=30) private String terminalType;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="store_id",nullable=false) private MerchantStore store;
 private LocalDateTime createdAt;
 @PrePersist void create(){createdAt=LocalDateTime.now();}
 public Long getTerminalId(){return terminalId;} public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;}
 public String getTerminalName(){return terminalName;} public void setTerminalName(String v){terminalName=v;}
 public String getTerminalType(){return terminalType;} public void setTerminalType(String v){terminalType=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public MerchantStore getStore(){return store;} public void setStore(MerchantStore v){store=v;}
 public LocalDateTime getCreatedAt(){return createdAt;}
}