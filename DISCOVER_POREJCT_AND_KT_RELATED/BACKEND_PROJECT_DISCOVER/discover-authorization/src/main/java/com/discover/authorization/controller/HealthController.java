
package com.discover.authorization.controller;

import com.discover.authorization.service.PaymentService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HealthController {

    private final PaymentService paymentService;

    // Constructor Injection
    public HealthController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/api/health")
    public String checkHealth() {
        return "Discover Authorization Application is UP!";
    }

	/*
	 * @GetMapping("/api/payment/status") public String checkPaymentService() {
	 * return paymentService.processPayment(); }
	 */
}
