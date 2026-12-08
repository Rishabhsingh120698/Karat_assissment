package com.discover.authorization.pos.shift.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class ClosePosShiftRequest {
    @NotNull @DecimalMin("0.00") private BigDecimal declaredClosingCash;
    @Size(max=500) private String closingNote;
    public BigDecimal getDeclaredClosingCash(){return declaredClosingCash;} public void setDeclaredClosingCash(BigDecimal v){declaredClosingCash=v;}
    public String getClosingNote(){return closingNote;} public void setClosingNote(String v){closingNote=v;}
}
