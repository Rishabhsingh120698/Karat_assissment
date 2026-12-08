package com.discover.authorization.pos.shift.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class OpenPosShiftRequest {
    @NotBlank private String terminalCode;
    @NotNull @DecimalMin("0.00") private BigDecimal openingCash;
    @NotBlank @Pattern(regexp="[A-Z]{3}") private String currencyCode;
    @Size(max=500) private String openingNote;
    public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;}
    public BigDecimal getOpeningCash(){return openingCash;} public void setOpeningCash(BigDecimal v){openingCash=v;}
    public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
    public String getOpeningNote(){return openingNote;} public void setOpeningNote(String v){openingNote=v;}
}
