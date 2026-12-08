package com.discover.authorization.merchant.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.merchant.entity.Merchant;
public interface MerchantRepository extends JpaRepository<Merchant,Long>{
 boolean existsByMerchantCode(String code);
 Optional<Merchant> findByMerchantCode(String code);
}
