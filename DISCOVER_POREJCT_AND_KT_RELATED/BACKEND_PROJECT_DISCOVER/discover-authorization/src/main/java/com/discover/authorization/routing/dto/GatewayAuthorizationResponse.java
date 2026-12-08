package com.discover.authorization.routing.dto;

import com.discover.authorization.dto.AuthorizationResponse;
import com.discover.authorization.risk.dto.RiskAssessmentResponse;

/** Combined gateway, risk-engine and optional issuer response. */
public class GatewayAuthorizationResponse {

    private GatewayRoutingResponse routing;
    private RiskAssessmentResponse riskAssessment;
    private String processingStatus;
    private String processingMessage;
    private AuthorizationResponse issuerResponse;

    public GatewayAuthorizationResponse(GatewayRoutingResponse routing,
            RiskAssessmentResponse riskAssessment, String processingStatus,
            String processingMessage, AuthorizationResponse issuerResponse) {
        this.routing = routing;
        this.riskAssessment = riskAssessment;
        this.processingStatus = processingStatus;
        this.processingMessage = processingMessage;
        this.issuerResponse = issuerResponse;
    }

    public GatewayRoutingResponse getRouting() { return routing; }
    public void setRouting(GatewayRoutingResponse routing) { this.routing = routing; }
    public RiskAssessmentResponse getRiskAssessment() { return riskAssessment; }
    public void setRiskAssessment(RiskAssessmentResponse riskAssessment) { this.riskAssessment = riskAssessment; }
    public String getProcessingStatus() { return processingStatus; }
    public void setProcessingStatus(String processingStatus) { this.processingStatus = processingStatus; }
    public String getProcessingMessage() { return processingMessage; }
    public void setProcessingMessage(String processingMessage) { this.processingMessage = processingMessage; }
    public AuthorizationResponse getIssuerResponse() { return issuerResponse; }
    public void setIssuerResponse(AuthorizationResponse issuerResponse) { this.issuerResponse = issuerResponse; }
}
