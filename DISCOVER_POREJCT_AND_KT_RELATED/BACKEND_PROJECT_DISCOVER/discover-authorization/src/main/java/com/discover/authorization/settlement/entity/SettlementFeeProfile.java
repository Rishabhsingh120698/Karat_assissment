package com.discover.authorization.settlement.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "settlement_fee_profiles",
        uniqueConstraints = @UniqueConstraint(name = "uk_settlement_fee_merchant", columnNames = "merchant_code"))
public class SettlementFeeProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "settlement_fee_profile_id")
    private Long settlementFeeProfileId;

    @Column(name = "merchant_code", nullable = false, length = 40)
    private String merchantCode;

    @Column(name = "acquirer_fee_rate", nullable = false, precision = 7, scale = 4)
    private BigDecimal acquirerFeeRate;

    @Column(name = "network_fee_rate", nullable = false, precision = 7, scale = 4)
    private BigDecimal networkFeeRate;

    @Column(name = "tax_rate", nullable = false, precision = 7, scale = 4)
    private BigDecimal taxRate;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public SettlementFeeProfile() { }

    @PrePersist
    public void beforeInsert() {
        LocalDateTime now = LocalDateTime.now();
        if (createdAt == null) createdAt = now;
        if (updatedAt == null) updatedAt = now;
        if (status == null) status = "ACTIVE";
    }

    @PreUpdate
    public void beforeUpdate() { updatedAt = LocalDateTime.now(); }

    public Long getSettlementFeeProfileId() { return settlementFeeProfileId; }
    public String getMerchantCode() { return merchantCode; }
    public void setMerchantCode(String merchantCode) { this.merchantCode = merchantCode; }
    public BigDecimal getAcquirerFeeRate() { return acquirerFeeRate; }
    public void setAcquirerFeeRate(BigDecimal acquirerFeeRate) { this.acquirerFeeRate = acquirerFeeRate; }
    public BigDecimal getNetworkFeeRate() { return networkFeeRate; }
    public void setNetworkFeeRate(BigDecimal networkFeeRate) { this.networkFeeRate = networkFeeRate; }
    public BigDecimal getTaxRate() { return taxRate; }
    public void setTaxRate(BigDecimal taxRate) { this.taxRate = taxRate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
}
