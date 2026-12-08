
package com.discover.authorization.mapper;

import com.discover.authorization.domain.AuthorizationRequest;
import com.discover.authorization.iso8583.elements.DataElement;
import com.discover.authorization.iso8583.message.ISO8583Message;
import com.discover.authorization.iso8583.message.MTI;

public class AuthorizationRequestMapperTest {

    public static void main(String[] args) {

        // Step 1: Create an ISO8583 message
        ISO8583Message message =
                new ISO8583Message(new MTI("1100"));

        message.setBitmap("7000000000000000");

        // Step 2: Add Data Elements

        // DE2 - Card Number
        message.addDataElement(
                new DataElement(
                        2,
                        "Primary Account Number",
                        "1234567890123456"
                )
        );

        // DE3 - Processing Code
        message.addDataElement(
                new DataElement(
                        3,
                        "Processing Code",
                        "000000"
                )
        );

        // DE4 - Transaction Amount
        message.addDataElement(
                new DataElement(
                        4,
                        "Transaction Amount",
                        "000000025000"
                )
        );

        // Step 3: Create Mapper
        AuthorizationRequestMapper mapper =
                new AuthorizationRequestMapper();

        // Step 4: Convert ISO8583 into business object
        AuthorizationRequest request =
                mapper.map(message);

        // Step 5: Display converted values
        System.out.println("AUTHORIZATION REQUEST");
        System.out.println("--------------------------------");

        System.out.println(
                "Card Number: " + request.getCardNumber()
        );

        System.out.println(
                "Processing Code: " + request.getProcessingCode()
        );

        System.out.println(
                "Transaction Amount: "
                        + request.getTransactionAmount()
        );

        System.out.println("--------------------------------");
        System.out.println("MAPPING SUCCESSFUL");
    }
}
