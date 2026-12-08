package com.discover.authorization.iso8583.integration.dto;

import com.discover.authorization.routing.dto.GatewayAuthorizationResponse;

public class ISO8583GatewayResponse {
    private String responseMti;
    private String responseBitmap;
    private String responseRawData;
    private String responseCode;
    private String responseMessage;
    private String transactionReference;
    private GatewayAuthorizationResponse gatewayResult;

    public ISO8583GatewayResponse(String responseMti, String responseBitmap,
            String responseRawData, String responseCode, String responseMessage,
            String transactionReference, GatewayAuthorizationResponse gatewayResult) {
        this.responseMti = responseMti;
        this.responseBitmap = responseBitmap;
        this.responseRawData = responseRawData;
        this.responseCode = responseCode;
        this.responseMessage = responseMessage;
        this.transactionReference = transactionReference;
        this.gatewayResult = gatewayResult;
    }
    public String getResponseMti() { return responseMti; }
    public String getResponseBitmap() { return responseBitmap; }
    public String getResponseRawData() { return responseRawData; }
    public String getResponseCode() { return responseCode; }
    public String getResponseMessage() { return responseMessage; }
    public String getTransactionReference() { return transactionReference; }
    public GatewayAuthorizationResponse getGatewayResult() { return gatewayResult; }
}
