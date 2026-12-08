package com.discover.authorization.iso8583.integration.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.discover.authorization.iso8583.integration.dto.ISO8583GatewayRequest;
import com.discover.authorization.iso8583.integration.dto.ISO8583GatewayResponse;
import com.discover.authorization.iso8583.message.ISO8583Message;
import com.discover.authorization.iso8583.elements.DataElement;
import com.discover.authorization.iso8583.processor.ISO8583MessageProcessor;
import com.discover.authorization.routing.dto.GatewayAuthorizationResponse;
import com.discover.authorization.routing.dto.GatewayPaymentRequest;
import com.discover.authorization.routing.service.PaymentRoutingService;

@Service
public class ISO8583GatewayIntegrationService {
    private final ISO8583MessageProcessor processor;
    private final PaymentRoutingService routingService;

    public ISO8583GatewayIntegrationService(ISO8583MessageProcessor processor,
            PaymentRoutingService routingService) {
        this.processor = processor;
        this.routingService = routingService;
    }

    public ISO8583GatewayResponse authorize(ISO8583GatewayRequest request) {
        if (!"0100".equals(request.getMti())) {
            throw new IllegalArgumentException("Only MTI 0100 authorization requests are accepted");
        }
        ISO8583Message message = processor.process(request.getMti(), request.getBitmap(), request.getRawData());
        Map<Integer, String> fields = new HashMap<>();
        for (DataElement element : message.getDataElements()) {
            fields.put(element.getElementNumber(), element.getValue());
        }
        require(fields, 3, 4, 7, 11, 18, 48, 49);
        if (!"000000".equals(fields.get(3))) {
            throw new IllegalArgumentException("Simulator currently supports purchase processing code DE3=000000 only");
        }
        if (!fields.get(4).matches("\\d{12}")) throw new IllegalArgumentException("DE4 must be 12 numeric minor-unit digits");
        if (!fields.get(7).matches("\\d{10}")) throw new IllegalArgumentException("DE7 must be MMddHHmmss (10 digits)");
        if (!fields.get(11).matches("\\d{6}")) throw new IllegalArgumentException("DE11 must be a six-digit STAN");
        if (!fields.get(18).matches("\\d{4}")) throw new IllegalArgumentException("DE18 must be a four-digit MCC");
        if (!fields.get(49).matches("\\d{3}")) throw new IllegalArgumentException("DE49 must be a three-digit numeric ISO currency code");

        Map<String, String> privateData = parsePrivateData(fields.get(48));
        GatewayPaymentRequest gateway = new GatewayPaymentRequest();
        gateway.setTransactionReference("ISO-" + fields.get(11) + "-" + fields.get(7));
        gateway.setCardToken(required(privateData, "TOKEN"));
        gateway.setMerchantCode(required(privateData, "MERCHANT"));
        gateway.setTerminalCode(required(privateData, "TERMINAL"));
        gateway.setAmount(new BigDecimal(fields.get(4)).movePointLeft(2).setScale(2, RoundingMode.UNNECESSARY));
        gateway.setCurrencyCode(currencyAlphaCode(fields.get(49)));
        gateway.setMcc(fields.get(18));

        GatewayAuthorizationResponse result = routingService.routeAndAuthorize(gateway);
        // Issuer response is intentionally null when the risk engine declines
        // or sends the transaction to manual review. Do not dereference it.
        String code;
        String messageText;
        String authorizationId = "";
        if (result.getIssuerResponse() != null) {
            code = result.getIssuerResponse().getResponseCode();
            messageText = result.getIssuerResponse().getResponseMessage();
            authorizationId = result.getIssuerResponse().getAuthorizationId();
        } else {
            code = "RISK_DECLINED".equals(result.getProcessingStatus()) ? "05" : "91";
            messageText = result.getProcessingMessage();
        }
        String responseMti = "0110";
        String responseBitmap = "3020000002010000"; // DE3, DE4, DE11, DE39 and DE48
        String privateResponse = "AUTH=" + safe(authorizationId)
                + "|MESSAGE=" + safe(messageText);
        String responseRaw = "000000" + fields.get(4) + fields.get(11) + code
                + String.format("%03d", privateResponse.length()) + privateResponse;
        return new ISO8583GatewayResponse(responseMti, responseBitmap, responseRaw,
                code, messageText, gateway.getTransactionReference(), result);
    }

    private void require(Map<Integer, String> fields, int... ids) {
        for (int id : ids) if (fields.get(id) == null || fields.get(id).isBlank())
            throw new IllegalArgumentException("Required ISO field DE" + id + " is missing");
    }
    private Map<String, String> parsePrivateData(String value) {
        Map<String, String> result = new HashMap<>();
        for (String part : value.split("\\|")) {
            int split = part.indexOf('=');
            if (split <= 0 || split == part.length() - 1) throw new IllegalArgumentException("Invalid DE48 format; expected KEY=VALUE pairs separated by | ");
            String key = part.substring(0, split).trim().toUpperCase();
            String val = part.substring(split + 1).trim();
            if (result.put(key, val) != null) throw new IllegalArgumentException("Duplicate DE48 key: " + key);
        }
        return result;
    }
    private String required(Map<String, String> values, String key) {
        String value = values.get(key);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("DE48 is missing " + key);
        return value;
    }
    private String currencyAlphaCode(String numericCode) {
        if ("356".equals(numericCode)) return "INR";
        if ("840".equals(numericCode)) return "USD";
        if ("978".equals(numericCode)) return "EUR";
        throw new IllegalArgumentException("Unsupported simulator currency numeric code in DE49: " + numericCode);
    }
    private String safe(String value) { return value == null ? "" : value.replace("|", "/"); }
}
