package com.discover.authorization.pos.shift.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "pos_cash_movements", indexes = @Index(name = "idx_pos_cash_movement_shift", columnList = "shift_id"))
public class PosCashMovement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "cash_movement_id") private Long cashMovementId;
    @Column(name = "shift_id", nullable = false) private Long shiftId;
    @Column(name = "movement_type", nullable = false, length = 20) private String movementType;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(nullable = false, length = 250) private String reason;
    @Column(name = "recorded_by", nullable = false, length = 80) private String recordedBy;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
    @PrePersist void onCreate(){if(createdAt==null)createdAt=LocalDateTime.now();}
    public Long getCashMovementId(){return cashMovementId;} public Long getShiftId(){return shiftId;} public void setShiftId(Long v){shiftId=v;}
    public String getMovementType(){return movementType;} public void setMovementType(String v){movementType=v;} public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
    public String getReason(){return reason;} public void setReason(String v){reason=v;} public String getRecordedBy(){return recordedBy;} public void setRecordedBy(String v){recordedBy=v;} public LocalDateTime getCreatedAt(){return createdAt;}
}
