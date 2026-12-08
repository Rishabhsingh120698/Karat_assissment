package com.discover.authorization.merchantportal.dto;

import jakarta.validation.constraints.NotBlank;

public class MerchantUserMappingRequest {
    @NotBlank private String username;
    @NotBlank private String merchantCode;
    public String getUsername() { return username; }
    public void setUsername(String v) { username = v; }
    public String getMerchantCode() { return merchantCode; }
    public void setMerchantCode(String v) { merchantCode = v; }
}
