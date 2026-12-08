package com.discover.authorization.merchant.dto;
import jakarta.validation.constraints.NotBlank;
public class TerminalRequest {
 @NotBlank private String terminalCode; @NotBlank private String terminalName; @NotBlank private String terminalType;
 public String getTerminalCode(){return terminalCode;} public void setTerminalCode(String v){terminalCode=v;}
 public String getTerminalName(){return terminalName;} public void setTerminalName(String v){terminalName=v;}
 public String getTerminalType(){return terminalType;} public void setTerminalType(String v){terminalType=v;}
}