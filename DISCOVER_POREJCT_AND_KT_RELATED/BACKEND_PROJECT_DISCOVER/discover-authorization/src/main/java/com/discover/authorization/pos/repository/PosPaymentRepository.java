package com.discover.authorization.pos.repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.pos.entity.PosPayment;
public interface PosPaymentRepository extends JpaRepository<PosPayment,Long> {
 Optional<PosPayment> findByTransactionReference(String reference);
 boolean existsByTransactionReference(String reference);
 Optional<PosPayment> findByPosPaymentIdAndMerchantCode(Long id,String merchantCode);
 List<PosPayment> findTop100ByTerminalCodeOrderByCreatedAtDesc(String terminalCode);
 List<PosPayment> findTop100ByMerchantCodeOrderByCreatedAtDesc(String merchantCode);
}
