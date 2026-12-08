package com.discover.authorization.routing.controller;

import com.discover.authorization.routing.dto.*;
import com.discover.authorization.routing.entity.*;
import com.discover.authorization.routing.service.PaymentRoutingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PaymentRoutingController {
    private final PaymentRoutingService service;

    public PaymentRoutingController(PaymentRoutingService service) {
        this.service = service;
    }

    @PostMapping("/acquirers")
    @ResponseStatus(HttpStatus.CREATED)
    public Acquirer acquirer(@Valid @RequestBody AcquirerRequest r) {
        return service.createAcquirer(r);
    }

    @GetMapping("/acquirers")
    public List<Acquirer> acquirers() { return service.getAcquirers(); }

    @PostMapping("/payment-networks")
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentNetwork network(@Valid @RequestBody NetworkRequest r) {
        return service.createNetwork(r);
    }

    @GetMapping("/payment-networks")
    public List<PaymentNetwork> networks() { return service.getNetworks(); }

    @PostMapping("/routing-rules")
    @ResponseStatus(HttpStatus.CREATED)
    public RoutingRule rule(@Valid @RequestBody RoutingRuleRequest r) {
        return service.createRule(r);
    }

    @GetMapping("/routing-rules")
    public List<RoutingRule> rules() { return service.getRules(); }

    @PostMapping("/gateway/payments/route")
    public GatewayRoutingResponse route(@Valid @RequestBody GatewayPaymentRequest r) {
        return service.route(r);
    }

    @PostMapping("/gateway/payments/authorize")
    public GatewayAuthorizationResponse routeAndAuthorize(
            @Valid @RequestBody GatewayPaymentRequest r) {
        return service.routeAndAuthorize(r);
    }
}
