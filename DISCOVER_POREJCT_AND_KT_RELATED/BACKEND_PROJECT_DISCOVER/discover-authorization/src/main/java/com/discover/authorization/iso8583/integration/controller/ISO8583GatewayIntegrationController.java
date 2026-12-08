package com.discover.authorization.iso8583.integration.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.iso8583.integration.dto.ISO8583GatewayRequest;
import com.discover.authorization.iso8583.integration.dto.ISO8583GatewayResponse;
import com.discover.authorization.iso8583.integration.service.ISO8583GatewayIntegrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/iso8583/gateway")
public class ISO8583GatewayIntegrationController {
    private final ISO8583GatewayIntegrationService service;
    public ISO8583GatewayIntegrationController(ISO8583GatewayIntegrationService service) { this.service = service; }
    @PostMapping("/authorize")
    public ISO8583GatewayResponse authorize(@Valid @RequestBody ISO8583GatewayRequest request) {
        return service.authorize(request);
    }
}
