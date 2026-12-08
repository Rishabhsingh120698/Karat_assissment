package com.discover.authorization.merchantportal.dto;

public class MerchantUserMappingResponse {
    private final Long mappingId; private final String username; private final Long merchantId;
    private final String merchantCode; private final String merchantName; private final String status;
    public MerchantUserMappingResponse(Long mappingId, String username, Long merchantId, String merchantCode, String merchantName, String status) {
        this.mappingId=mappingId; this.username=username; this.merchantId=merchantId; this.merchantCode=merchantCode; this.merchantName=merchantName; this.status=status;
    }
    public Long getMappingId(){return mappingId;} public String getUsername(){return username;}
    public Long getMerchantId(){return merchantId;} public String getMerchantCode(){return merchantCode;}
    public String getMerchantName(){return merchantName;} public String getStatus(){return status;}
}
