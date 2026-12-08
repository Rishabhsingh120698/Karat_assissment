package com.discover.authorization.settlement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.discover.authorization.settlement.entity.SettlementFeeProfile;

public interface SettlementFeeProfileRepository extends JpaRepository<SettlementFeeProfile, Long> {
    boolean existsByMerchantCode(String merchantCode);
    Optional<SettlementFeeProfile> findByMerchantCode(String merchantCode);
}
