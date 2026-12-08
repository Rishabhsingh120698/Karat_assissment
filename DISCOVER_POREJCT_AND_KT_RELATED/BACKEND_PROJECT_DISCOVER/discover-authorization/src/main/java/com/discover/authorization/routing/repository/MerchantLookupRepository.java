package com.discover.authorization.routing.repository;
import com.discover.authorization.merchant.entity.Merchant;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface MerchantLookupRepository extends JpaRepository<Merchant,Long>{Optional<Merchant> findByMerchantCode(String merchantCode);}
