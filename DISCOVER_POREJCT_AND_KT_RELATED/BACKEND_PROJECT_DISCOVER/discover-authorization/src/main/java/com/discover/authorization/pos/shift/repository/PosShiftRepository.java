package com.discover.authorization.pos.shift.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.pos.shift.entity.PosShift;

public interface PosShiftRepository extends JpaRepository<PosShift, Long> {
    boolean existsByUsernameAndTerminalCodeAndStatus(String username, String terminalCode, String status);
    Optional<PosShift> findByShiftIdAndMerchantCode(Long shiftId, String merchantCode);
    Optional<PosShift> findFirstByUsernameAndMerchantCodeAndStatusOrderByOpenedAtDesc(String username, String merchantCode, String status);
    List<PosShift> findTop100ByMerchantCodeOrderByOpenedAtDesc(String merchantCode);
    List<PosShift> findTop100ByUsernameAndMerchantCodeOrderByOpenedAtDesc(String username, String merchantCode);
}
