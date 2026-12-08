package com.discover.authorization.merchant.repository;
import com.discover.authorization.merchant.entity.PosTerminal;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface PosTerminalRepository extends JpaRepository<PosTerminal,Long>{
 boolean existsByTerminalCode(String code);
 java.util.Optional<PosTerminal> findByTerminalCode(String code);
 List<PosTerminal> findByStore_StoreId(Long storeId);
 List<PosTerminal> findByStore_Merchant_MerchantId(Long merchantId);
}
