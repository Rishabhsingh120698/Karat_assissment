package com.discover.authorization.routing.entity;
import jakarta.persistence.*;
@Entity @Table(name="payment_networks")
public class PaymentNetwork {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long networkId;
 @Column(nullable=false,unique=true,length=40) private String networkCode;
 @Column(nullable=false,length=100) private String networkName;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 public Long getNetworkId(){return networkId;} public String getNetworkCode(){return networkCode;} public void setNetworkCode(String v){networkCode=v;}
 public String getNetworkName(){return networkName;} public void setNetworkName(String v){networkName=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
