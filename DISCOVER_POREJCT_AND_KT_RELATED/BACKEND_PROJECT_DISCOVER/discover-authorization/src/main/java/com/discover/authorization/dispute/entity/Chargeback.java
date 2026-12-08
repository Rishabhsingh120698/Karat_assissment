package com.discover.authorization.dispute.entity;
import java.math.BigDecimal; import java.time.LocalDateTime; import jakarta.persistence.*;
@Entity @Table(name="chargebacks",uniqueConstraints=@UniqueConstraint(name="uk_chargeback_dispute",columnNames="dispute_id"))
public class Chargeback {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) @Column(name="chargeback_id") private Long chargebackId;
 @Column(name="dispute_id",nullable=false) private Long disputeId;
 @Column(name="chargeback_reference",nullable=false,unique=true,length=80) private String chargebackReference;
 @Column(name="chargeback_amount",nullable=false,precision=19,scale=2) private BigDecimal chargebackAmount;
 @Column(nullable=false,length=30) private String status;
 @Column(name="created_at",nullable=false) private LocalDateTime createdAt;
 @Column(name="updated_at",nullable=false) private LocalDateTime updatedAt;
 public Chargeback(){} @PrePersist public void beforeInsert(){LocalDateTime n=LocalDateTime.now();if(createdAt==null)createdAt=n;if(updatedAt==null)updatedAt=n;if(status==null)status="INITIATED";} @PreUpdate public void beforeUpdate(){updatedAt=LocalDateTime.now();}
 public Long getChargebackId(){return chargebackId;} public Long getDisputeId(){return disputeId;} public void setDisputeId(Long v){disputeId=v;} public String getChargebackReference(){return chargebackReference;} public void setChargebackReference(String v){chargebackReference=v;} public BigDecimal getChargebackAmount(){return chargebackAmount;} public void setChargebackAmount(BigDecimal v){chargebackAmount=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;} public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
}
