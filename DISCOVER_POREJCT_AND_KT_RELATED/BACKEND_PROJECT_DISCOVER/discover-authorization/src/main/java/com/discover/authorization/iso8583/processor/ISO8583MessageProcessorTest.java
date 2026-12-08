
package com.discover.authorization.iso8583.processor;

import com.discover.authorization.iso8583.message.ISO8583Message;

public class ISO8583MessageProcessorTest {

    public static void main(String[] args) {

        ISO8583MessageProcessor processor =
                new ISO8583MessageProcessor();

        // TEST 1: Valid ISO8583 message

        System.out.println("TEST 1: VALID MESSAGE");
        System.out.println("--------------------------------");

        String validRawData =
                "161234567890123456"
                + "000000"
                + "000000025000";

        try {

            ISO8583Message message = processor.process(
                    "1100",
                    "7000000000000000",
                    validRawData
            );

            message.displayMessage();

            System.out.println("PROCESSING SUCCESSFUL");

        } catch (IllegalArgumentException exception) {

            System.out.println(
                    "PROCESSING FAILED: " + exception.getMessage()
            );
        }


        // TEST 2: Invalid MTI

        System.out.println("\nTEST 2: INVALID MTI");
        System.out.println("--------------------------------");

        try {

            processor.process(
                    "11AB",
                    "7000000000000000",
                    validRawData
            );

            System.out.println("PROCESSING SUCCESSFUL");

        } catch (IllegalArgumentException exception) {

            System.out.println(
                    "PROCESSING FAILED: " + exception.getMessage()
            );
        }
    }
}
