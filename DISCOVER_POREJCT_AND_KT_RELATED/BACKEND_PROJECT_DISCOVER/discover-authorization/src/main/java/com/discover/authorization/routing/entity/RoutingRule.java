package com.discover.authorization.routing.entity;
import jakarta.persistence.*;
@Entity @Table(name="routing_rules")
public class RoutingRule {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long routingRuleId;
 @Column(nullable=false,unique=true,length=50) private String ruleCode;
 @Column(nullable=false,length=4) private String mcc;
 @Column(nullable=false,length=3) private String currencyCode;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="acquirer_id") private Acquirer acquirer;
 @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="network_id") private PaymentNetwork network;
 @Column(nullable=false) private Integer priority=100;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 public Long getRoutingRuleId(){return routingRuleId;} public String getRuleCode(){return ruleCode;} public void setRuleCode(String v){ruleCode=v;}
 public String getMcc(){return mcc;} public void setMcc(String v){mcc=v;} public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
 public Acquirer getAcquirer(){return acquirer;} public void setAcquirer(Acquirer v){acquirer=v;}
 public PaymentNetwork getNetwork(){return network;} public void setNetwork(PaymentNetwork v){network=v;}
 public Integer getPriority(){return priority;} public void setPriority(Integer v){priority=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
