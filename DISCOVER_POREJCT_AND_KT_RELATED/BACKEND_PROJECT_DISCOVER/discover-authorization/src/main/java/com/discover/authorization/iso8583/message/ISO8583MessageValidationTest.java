
package com.discover.authorization.iso8583.message;

import java.util.List;

import com.discover.authorization.iso8583.elements.DataElement;
import com.discover.authorization.iso8583.parser.ISO8583MessageParser;

public class ISO8583MessageValidationTest {

    public static void main(String[] args) {

        // Step 1: Prepare message details
        String mti = "1100";
        String bitmap = "7000000000000000";

        String rawData =
                "161234567890123456"
                + "000000"
                + "000000025000";

        // Step 2: Parse complete message
        ISO8583MessageParser parser =
                new ISO8583MessageParser();

        ISO8583Message message =
                parser.parseMessage(mti, bitmap, rawData);

        // Step 3: Validate complete message
        ISO8583MessageValidator validator =
                new ISO8583MessageValidator();

        List<String> errors = validator.validate(message);

        // Step 4: Display validation results
        System.out.println("ISO8583 MESSAGE VALIDATION");
        System.out.println("--------------------------------");

        if (errors.isEmpty()) {

            System.out.println("No validation errors found.");

            System.out.println(
                    "MESSAGE VALIDATION: PASSED"
            );

        } else {

            for (String error : errors) {
                System.out.println("ERROR: " + error);
            }

            System.out.println(
                    "MESSAGE VALIDATION: FAILED"
            );
        }
    }
}
