package com.discover.authorization.merchantportal.dto;

public class MerchantTerminalOptionResponse {
    private final Long terminalId;
    private final String terminalCode;
    private final String terminalName;
    private final String terminalType;
    private final String status;
    private final Long storeId;
    private final String storeName;

    public MerchantTerminalOptionResponse(Long terminalId, String terminalCode, String terminalName,
            String terminalType, String status, Long storeId, String storeName) {
        this.terminalId = terminalId;
        this.terminalCode = terminalCode;
        this.terminalName = terminalName;
        this.terminalType = terminalType;
        this.status = status;
        this.storeId = storeId;
        this.storeName = storeName;
    }
    public Long getTerminalId() { return terminalId; }
    public String getTerminalCode() { return terminalCode; }
    public String getTerminalName() { return terminalName; }
    public String getTerminalType() { return terminalType; }
    public String getStatus() { return status; }
    public Long getStoreId() { return storeId; }
    public String getStoreName() { return storeName; }
}
