package com.discover.authorization.merchantportal.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "merchant_user_mappings", uniqueConstraints = {
    @UniqueConstraint(name = "uk_merchant_user_mapping_username", columnNames = "username")
})
public class MerchantUserMapping {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "mapping_id") private Long mappingId;
    @Column(nullable = false, unique = true, length = 80) private String username;
    @Column(name = "merchant_id", nullable = false) private Long merchantId;
    @Column(nullable = false, length = 20) private String status = "ACTIVE";
    @Column(name = "created_at", nullable = false, updatable = false) private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { if (createdAt == null) createdAt = LocalDateTime.now(); if (status == null) status = "ACTIVE"; }
    public Long getMappingId() { return mappingId; }
    public String getUsername() { return username; }
    public void setUsername(String v) { username = v; }
    public Long getMerchantId() { return merchantId; }
    public void setMerchantId(Long v) { merchantId = v; }
    public String getStatus() { return status; }
    public void setStatus(String v) { status = v; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
