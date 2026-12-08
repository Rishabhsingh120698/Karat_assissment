package com.discover.authorization.pos.shift.dto;

import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public class CashMovementRequest {
    @NotBlank @Pattern(regexp="CASH_IN|CASH_OUT") private String movementType;
    @NotNull @DecimalMin(value="0.01") private BigDecimal amount;
    @NotBlank @Size(max=250) private String reason;
    public String getMovementType(){return movementType;} public void setMovementType(String v){movementType=v;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
    public String getReason(){return reason;} public void setReason(String v){reason=v;}
}
