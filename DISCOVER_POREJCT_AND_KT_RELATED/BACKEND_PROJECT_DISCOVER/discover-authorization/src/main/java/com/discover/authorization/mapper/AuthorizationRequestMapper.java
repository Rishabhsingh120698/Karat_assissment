
package com.discover.authorization.mapper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.discover.authorization.domain.AuthorizationRequest;
import com.discover.authorization.iso8583.elements.DataElement;
import com.discover.authorization.iso8583.message.ISO8583Message;

@Component
public class AuthorizationRequestMapper {

    public AuthorizationRequest map(
            ISO8583Message message) {

        if (message == null) {
            throw new IllegalArgumentException(
                    "ISO8583 message cannot be null");
        }

        // Store Data Elements using their field numbers
        Map<Integer, String> fields = new HashMap<>();

        for (DataElement element : message.getDataElements()) {

            fields.put(
                    element.getElementNumber(),
                    element.getValue()
            );
        }

        // Extract DE2, DE3 and DE4
        String cardNumber = fields.get(2);
        String processingCode = fields.get(3);
        String amountValue = fields.get(4);

        if (cardNumber == null
                || processingCode == null
                || amountValue == null) {

            throw new IllegalArgumentException(
                    "Required ISO8583 Data Elements are missing");
        }

        // Convert minor units into decimal amount
        BigDecimal transactionAmount =
                new BigDecimal(amountValue).movePointLeft(2);

        // Create business request
        AuthorizationRequest request =
                new AuthorizationRequest();

        request.setCardNumber(cardNumber);
        request.setProcessingCode(processingCode);
        request.setTransactionAmount(transactionAmount);

        return request;
    }
}
