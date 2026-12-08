
package com.discover.authorization.iso8583.parser;

import com.discover.authorization.iso8583.message.ISO8583Message;

public class ISO8583CompleteParserTest {

    public static void main(String[] args) {

        ISO8583MessageParser parser =
                new ISO8583MessageParser();

        // TEST 1: Valid ISO8583 message

        System.out.println("TEST 1: VALID MESSAGE");
        System.out.println("------------------------------");

        String validRawData =
                "161234567890123456"
                + "000000"
                + "000000025000";

        try {

            ISO8583Message message = parser.parseMessage(
                    "1100",
                    "7000000000000000",
                    validRawData
            );

            message.displayMessage();

            System.out.println("PARSING SUCCESSFUL");

        } catch (IllegalArgumentException exception) {

            System.out.println("ERROR: " + exception.getMessage());
        }


        // TEST 2: Unexpected trailing data

        System.out.println("\nTEST 2: TRAILING DATA");
        System.out.println("------------------------------");

        String invalidRawData =
                "161234567890123456"
                + "000000"
                + "000000025000"
                + "XYZ";

        try {

            parser.parseMessage(
                    "1100",
                    "7000000000000000",
                    invalidRawData
            );

            System.out.println("PARSING SUCCESSFUL");

        } catch (IllegalArgumentException exception) {

            System.out.println("PARSING ERROR: "
                    + exception.getMessage());
        }
    }
}
