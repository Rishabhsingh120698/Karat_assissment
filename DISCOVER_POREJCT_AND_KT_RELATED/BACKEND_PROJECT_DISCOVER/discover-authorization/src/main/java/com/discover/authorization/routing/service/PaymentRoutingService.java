package com.discover.authorization.routing.service;

import com.discover.authorization.dto.AuthorizationRequest;
import com.discover.authorization.dto.AuthorizationResponse;
import com.discover.authorization.merchant.entity.Merchant;
import com.discover.authorization.merchant.entity.PosTerminal;
import com.discover.authorization.risk.dto.RiskAssessmentRequest;
import com.discover.authorization.risk.dto.RiskAssessmentResponse;
import com.discover.authorization.risk.service.RiskAssessmentService;
import com.discover.authorization.routing.dto.*;
import com.discover.authorization.routing.entity.*;
import com.discover.authorization.routing.repository.*;
import com.discover.authorization.service.AuthorizationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PaymentRoutingService {
    private final AcquirerRepository acquirers;
    private final PaymentNetworkRepository networks;
    private final RoutingRuleRepository rules;
    private final MerchantLookupRepository merchants;
    private final TerminalLookupRepository terminals;
    private final AuthorizationService authorizationService;
    private final RiskAssessmentService riskAssessmentService;

    public PaymentRoutingService(AcquirerRepository acquirers,
            PaymentNetworkRepository networks, RoutingRuleRepository rules,
            MerchantLookupRepository merchants, TerminalLookupRepository terminals,
            AuthorizationService authorizationService,
            RiskAssessmentService riskAssessmentService) {
        this.acquirers = acquirers;
        this.networks = networks;
        this.rules = rules;
        this.merchants = merchants;
        this.terminals = terminals;
        this.authorizationService = authorizationService;
        this.riskAssessmentService = riskAssessmentService;
    }

    @Transactional
    public Acquirer createAcquirer(AcquirerRequest r) {
        if (acquirers.existsByAcquirerCode(r.getAcquirerCode()))
            throw new IllegalArgumentException("Acquirer code already exists");
        Acquirer a = new Acquirer();
        a.setAcquirerCode(r.getAcquirerCode());
        a.setAcquirerName(r.getAcquirerName());
        return acquirers.save(a);
    }

    @Transactional
    public PaymentNetwork createNetwork(NetworkRequest r) {
        if (networks.existsByNetworkCode(r.getNetworkCode()))
            throw new IllegalArgumentException("Network code already exists");
        PaymentNetwork n = new PaymentNetwork();
        n.setNetworkCode(r.getNetworkCode());
        n.setNetworkName(r.getNetworkName());
        return networks.save(n);
    }

    @Transactional
    public RoutingRule createRule(RoutingRuleRequest r) {
        if (rules.existsByRuleCode(r.getRuleCode()))
            throw new IllegalArgumentException("Rule code already exists");
        Acquirer a = acquirers.findById(r.getAcquirerId())
                .orElseThrow(() -> new IllegalArgumentException("Acquirer not found"));
        PaymentNetwork n = networks.findById(r.getNetworkId())
                .orElseThrow(() -> new IllegalArgumentException("Network not found"));
        if (!"ACTIVE".equals(a.getStatus()) || !"ACTIVE".equals(n.getStatus()))
            throw new IllegalStateException("Acquirer and network must be ACTIVE");
        RoutingRule rule = new RoutingRule();
        rule.setRuleCode(r.getRuleCode());
        rule.setMcc(r.getMcc());
        rule.setCurrencyCode(r.getCurrencyCode());
        rule.setAcquirer(a);
        rule.setNetwork(n);
        rule.setPriority(r.getPriority());
        return rules.save(rule);
    }

    @Transactional(readOnly = true)
    public List<Acquirer> getAcquirers() { return acquirers.findAll(); }
    @Transactional(readOnly = true)
    public List<PaymentNetwork> getNetworks() { return networks.findAll(); }
    @Transactional(readOnly = true)
    public List<RoutingRule> getRules() { return rules.findAll(); }

    @Transactional(readOnly = true)
    public GatewayRoutingResponse route(GatewayPaymentRequest r) {
        RoutingRule selected = validateAndSelectRoute(r);
        Merchant merchant = merchants.findByMerchantCode(r.getMerchantCode())
                .orElseThrow(() -> new IllegalArgumentException("Merchant not found"));
        return new GatewayRoutingResponse(r.getTransactionReference(),
                merchant.getMerchantCode(), r.getTerminalCode(),
                selected.getAcquirer().getAcquirerCode(),
                selected.getNetwork().getNetworkCode(), selected.getRoutingRuleId(),
                "ROUTED", "Routing decision created; issuer authorization is the next step.");
    }

    @Transactional
    public GatewayAuthorizationResponse routeAndAuthorize(GatewayPaymentRequest r) {
        RoutingRule selected = validateAndSelectRoute(r);
        Merchant merchant = merchants.findByMerchantCode(r.getMerchantCode())
                .orElseThrow(() -> new IllegalArgumentException("Merchant not found"));

        GatewayRoutingResponse routeResponse = new GatewayRoutingResponse(
                r.getTransactionReference(), merchant.getMerchantCode(), r.getTerminalCode(),
                selected.getAcquirer().getAcquirerCode(), selected.getNetwork().getNetworkCode(),
                selected.getRoutingRuleId(), "ROUTED", "Payment route selected.");

        RiskAssessmentRequest riskRequest = new RiskAssessmentRequest();
        riskRequest.setTransactionReference(r.getTransactionReference());
        riskRequest.setCardToken(r.getCardToken());
        riskRequest.setTransactionAmount(r.getAmount());
        riskRequest.setCurrencyCode(r.getCurrencyCode());
        riskRequest.setMerchantId(r.getMerchantCode());
        riskRequest.setMerchantCategoryCode(r.getMcc());

        RiskAssessmentResponse risk = riskAssessmentService.assess(riskRequest);

        if ("DECLINE".equals(risk.getRiskDecision())) {
            return new GatewayAuthorizationResponse(routeResponse, risk, "RISK_DECLINED",
                    "Risk engine declined this payment before issuer authorization.", null);
        }
        if ("REVIEW".equals(risk.getRiskDecision())) {
            return new GatewayAuthorizationResponse(routeResponse, risk, "PENDING_REVIEW",
                    "Payment requires manual risk review; issuer authorization was not attempted.", null);
        }

        AuthorizationRequest authorizationRequest = new AuthorizationRequest();
        authorizationRequest.setTransactionReference(r.getTransactionReference());
        authorizationRequest.setCardToken(r.getCardToken());
        authorizationRequest.setTransactionAmount(r.getAmount());
        authorizationRequest.setCurrencyCode(r.getCurrencyCode());
        authorizationRequest.setMerchantId(r.getMerchantCode());
        authorizationRequest.setMerchantCategoryCode(r.getMcc());
        authorizationRequest.setTransactionType("PURCHASE");

        AuthorizationResponse issuerResponse = authorizationService.authorize(authorizationRequest);
        return new GatewayAuthorizationResponse(routeResponse, risk, "ISSUER_PROCESSED",
                "Low-risk payment forwarded to issuer authorization.", issuerResponse);
    }

    private RoutingRule validateAndSelectRoute(GatewayPaymentRequest r) {
        Merchant merchant = merchants.findByMerchantCode(r.getMerchantCode())
                .orElseThrow(() -> new IllegalArgumentException("Merchant not found"));
        if (!"ACTIVE".equals(merchant.getStatus()))
            throw new IllegalStateException("Merchant is not ACTIVE");
        PosTerminal terminal = terminals.findByTerminalCode(r.getTerminalCode())
                .orElseThrow(() -> new IllegalArgumentException("POS terminal not found"));
        if (!"ACTIVE".equals(terminal.getStatus())
                || !"ACTIVE".equals(terminal.getStore().getStatus())
                || !"ACTIVE".equals(terminal.getStore().getMerchant().getStatus()))
            throw new IllegalStateException("Terminal, store or merchant is not ACTIVE");
        if (!terminal.getStore().getMerchant().getMerchantCode().equals(merchant.getMerchantCode()))
            throw new IllegalArgumentException("Terminal does not belong to supplied merchant");
        if (!merchant.getMcc().equals(r.getMcc()))
            throw new IllegalArgumentException("Request MCC does not match merchant MCC");
        List<RoutingRule> matches = rules.findByMccAndCurrencyCodeAndStatusOrderByPriorityAsc(
                r.getMcc(), r.getCurrencyCode(), "ACTIVE");
        return matches.stream()
                .filter(x -> "ACTIVE".equals(x.getAcquirer().getStatus())
                        && "ACTIVE".equals(x.getNetwork().getStatus()))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No active routing rule for MCC/currency"));
    }
}
