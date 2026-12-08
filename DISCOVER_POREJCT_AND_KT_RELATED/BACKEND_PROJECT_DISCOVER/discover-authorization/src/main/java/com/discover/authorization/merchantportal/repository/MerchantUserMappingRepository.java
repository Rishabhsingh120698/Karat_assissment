package com.discover.authorization.merchantportal.repository;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.merchantportal.entity.MerchantUserMapping;
public interface MerchantUserMappingRepository extends JpaRepository<MerchantUserMapping, Long> {
 Optional<MerchantUserMapping> findByUsername(String username);
 Optional<MerchantUserMapping> findByUsernameAndStatus(String username, String status);
 boolean existsByUsername(String username);
}
