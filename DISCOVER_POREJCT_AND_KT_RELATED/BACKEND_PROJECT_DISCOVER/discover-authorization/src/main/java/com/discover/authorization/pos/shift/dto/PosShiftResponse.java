package com.discover.authorization.pos.shift.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PosShiftResponse {
    private Long shiftId; private String merchantCode; private String terminalCode; private String username; private String status;
    private BigDecimal openingCash; private BigDecimal cashIn; private BigDecimal cashOut; private BigDecimal cashSales; private BigDecimal expectedClosingCash;
    private BigDecimal declaredClosingCash; private BigDecimal cashVariance; private String currencyCode;
    private LocalDateTime openedAt; private LocalDateTime closedAt; private String openingNote; private String closingNote;
    public Long getShiftId(){return shiftId;} public void setShiftId(Long v){shiftId=v;} public String getMerchantCode(){return merchantCode;} public void setMerchantCode(String v){merchantCode=v;}
    public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;} public BigDecimal getOpeningCash(){return openingCash;} public void setOpeningCash(BigDecimal v){openingCash=v;}
    public BigDecimal getCashIn(){return cashIn;} public void setCashIn(BigDecimal v){cashIn=v;} public BigDecimal getCashOut(){return cashOut;} public void setCashOut(BigDecimal v){cashOut=v;}
    public BigDecimal getCashSales(){return cashSales;} public void setCashSales(BigDecimal v){cashSales=v;}
    public BigDecimal getExpectedClosingCash(){return expectedClosingCash;} public void setExpectedClosingCash(BigDecimal v){expectedClosingCash=v;}
    public BigDecimal getDeclaredClosingCash(){return declaredClosingCash;} public void setDeclaredClosingCash(BigDecimal v){declaredClosingCash=v;}
    public BigDecimal getCashVariance(){return cashVariance;} public void setCashVariance(BigDecimal v){cashVariance=v;} public String getCurrencyCode(){return currencyCode;} public void setCurrencyCode(String v){currencyCode=v;}
    public LocalDateTime getOpenedAt(){return openedAt;} public void setOpenedAt(LocalDateTime v){openedAt=v;} public LocalDateTime getClosedAt(){return closedAt;} public void setClosedAt(LocalDateTime v){closedAt=v;}
    public String getOpeningNote(){return openingNote;} public void setOpeningNote(String v){openingNote=v;} public String getClosingNote(){return closingNote;} public void setClosingNote(String v){closingNote=v;}
}
