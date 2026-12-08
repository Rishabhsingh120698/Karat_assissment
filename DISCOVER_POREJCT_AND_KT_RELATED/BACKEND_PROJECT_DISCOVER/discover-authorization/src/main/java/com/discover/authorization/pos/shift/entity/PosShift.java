package com.discover.authorization.pos.shift.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "pos_shifts", indexes = {
    @Index(name = "idx_pos_shift_user_terminal_status", columnList = "username,terminal_code,status")
})
public class PosShift {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "shift_id") private Long shiftId;
    @Column(name = "merchant_code", nullable = false, length = 40) private String merchantCode;
    @Column(name = "terminal_code", nullable = false, length = 40) private String terminalCode;
    @Column(nullable = false, length = 80) private String username;
    @Column(nullable = false, precision = 19, scale = 2) private BigDecimal openingCash;
    @Column(precision = 19, scale = 2) private BigDecimal declaredClosingCash;
    @Column(nullable = false, length = 3) private String currencyCode;
    @Column(nullable = false, length = 20) private String status;
    @Column(name = "opened_at", nullable = false) private LocalDateTime openedAt;
    @Column(name = "closed_at") private LocalDateTime closedAt;
    @Column(length = 500) private String openingNote;
    @Column(length = 500) private String closingNote;
    @PrePersist void onCreate() { if (openedAt == null) openedAt = LocalDateTime.now(); if (status == null) status = "OPEN"; }
    public Long getShiftId(){return shiftId;} public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;}
    public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public BigDecimal getOpeningCash(){return openingCash;} public void setOpeningCash(BigDecimal v){openingCash=v;} public BigDecimal getDeclaredClosingCash(){return declaredClosingCash;} public void setDeclaredClosingCash(BigDecimal v){declaredClosingCash=v;}
    public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public LocalDateTime getOpenedAt(){return openedAt;} public LocalDateTime getClosedAt(){return closedAt;} public void setClosedAt(LocalDateTime v){closedAt=v;}
    public String getOpeningNote(){return openingNote;} public void setOpeningNote(String v){openingNote=v;} public String getClosingNote(){return closingNote;} public void setClosingNote(String v){closingNote=v;}
}
