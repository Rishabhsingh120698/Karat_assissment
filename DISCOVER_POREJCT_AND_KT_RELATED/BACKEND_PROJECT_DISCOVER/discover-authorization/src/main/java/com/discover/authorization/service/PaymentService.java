
package com.discover.authorization.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.discover.authorization.dto.PaymentRequest;
import com.discover.authorization.dto.PaymentResponse;

@Service
public class PaymentService {

    public PaymentResponse processPayment(PaymentRequest request) {

        PaymentResponse response = new PaymentResponse();

        response.setTransactionReference(
                request.getTransactionReference());

        response.setStatus("APPROVED");

        response.setResponseCode("00");

        response.setAuthorizationId(
                UUID.randomUUID().toString().substring(0, 8));

        response.setResponseMessage(
                "Payment authorization successful");

        return response;
    }
}
