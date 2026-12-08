package com.discover.authorization.pos.shift.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import com.discover.authorization.pos.shift.entity.PosCashMovement;

public interface PosCashMovementRepository extends JpaRepository<PosCashMovement, Long> {
    List<PosCashMovement> findByShiftIdOrderByCreatedAtAsc(Long shiftId);
}
