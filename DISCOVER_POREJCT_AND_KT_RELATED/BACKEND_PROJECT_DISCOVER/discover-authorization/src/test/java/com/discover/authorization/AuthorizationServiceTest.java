
package com.discover.authorization;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.discover.authorization.dto.AuthorizationRequest;
import com.discover.authorization.dto.AuthorizationResponse;
import com.discover.authorization.service.AuthorizationService;

@SpringBootTest
class AuthorizationServiceTest {

    @Autowired
    private AuthorizationService authorizationService;

    @Test
    void testSuccessfulPurchase() {

        AuthorizationRequest request = new AuthorizationRequest();

        request.setTransactionReference("TEST-TXN-10001");
        request.setCardToken("TOKEN-TEST-0001");
        request.setTransactionAmount(new BigDecimal("250.00"));
        request.setCurrencyCode("INR");
        request.setMerchantId("MERCHANT-1001");
        request.setMerchantCategoryCode("5411");
        request.setTransactionType("PURCHASE");

        AuthorizationResponse response =
                authorizationService.authorize(request);

        System.out.println("SUCCESSFUL PURCHASE");
        displayResponse(response);
    }

    private void displayResponse(AuthorizationResponse response) {

        System.out.println("Status: "
                + response.getAuthorizationStatus());

        System.out.println("Response Code: "
                + response.getResponseCode());

        System.out.println("Message: "
                + response.getResponseMessage());

        System.out.println("Amount: "
                + response.getTransactionAmount());

        System.out.println("Authorization ID: "
                + response.getAuthorizationId());
    }
}
