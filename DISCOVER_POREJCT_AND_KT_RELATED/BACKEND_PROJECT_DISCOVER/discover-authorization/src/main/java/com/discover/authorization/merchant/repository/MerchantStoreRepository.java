package com.discover.authorization.merchant.repository;
import com.discover.authorization.merchant.entity.MerchantStore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MerchantStoreRepository extends JpaRepository<MerchantStore,Long>{
 boolean existsByStoreCode(String code); List<MerchantStore> findByMerchant_MerchantId(Long merchantId);
}