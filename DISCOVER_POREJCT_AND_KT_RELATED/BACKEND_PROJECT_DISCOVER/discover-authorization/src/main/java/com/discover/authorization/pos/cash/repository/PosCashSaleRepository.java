package com.discover.authorization.pos.cash.repository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.discover.authorization.pos.cash.entity.PosCashSale;
public interface PosCashSaleRepository extends JpaRepository<PosCashSale,Long> {
 boolean existsByTransactionReference(String reference);
 List<PosCashSale> findByShiftIdOrderByCreatedAtAsc(Long shiftId);
 @Query("select coalesce(sum(s.saleAmount),0) from PosCashSale s where s.shiftId=:shiftId and s.status='COMPLETED'")
 BigDecimal sumCompletedSalesByShiftId(@Param("shiftId") Long shiftId);
}
