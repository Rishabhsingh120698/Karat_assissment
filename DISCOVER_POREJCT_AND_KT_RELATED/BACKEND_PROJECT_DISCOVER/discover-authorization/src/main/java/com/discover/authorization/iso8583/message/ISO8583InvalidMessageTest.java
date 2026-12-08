package com.discover.authorization.iso8583.message;

import java.util.List;

import com.discover.authorization.iso8583.elements.DataElement;

public class ISO8583InvalidMessageTest {

    public static void main(String[] args) {

        ISO8583MessageValidator validator =
                new ISO8583MessageValidator();

        // TEST 1: Invalid MTI
        ISO8583Message message1 = new ISO8583Message(
                new MTI("11AB"));

        message1.setBitmap("7000000000000000");

        message1.addDataElement(
                new DataElement(2, "Primary Account Number",
                        "1234567890123456"));

        message1.addDataElement(
                new DataElement(3, "Processing Code", "000000"));

        message1.addDataElement(
                new DataElement(4, "Transaction Amount", "000000025000"));

        testMessage("TEST 1: INVALID MTI", validator, message1);


        // TEST 2: Missing Data Element DE4
        ISO8583Message message2 = new ISO8583Message(
                new MTI("1100"));

        message2.setBitmap("7000000000000000");

        message2.addDataElement(
                new DataElement(2, "Primary Account Number",
                        "1234567890123456"));

        message2.addDataElement(
                new DataElement(3, "Processing Code", "000000"));

        testMessage("TEST 2: MISSING DATA ELEMENT", validator, message2);


        // TEST 3: Duplicate Data Element DE3
        ISO8583Message message3 = new ISO8583Message(
                new MTI("1100"));

        message3.setBitmap("7000000000000000");

        message3.addDataElement(
                new DataElement(2, "Primary Account Number",
                        "1234567890123456"));

        message3.addDataElement(
                new DataElement(3, "Processing Code", "000000"));

        message3.addDataElement(
                new DataElement(3, "Processing Code", "123456"));

        message3.addDataElement(
                new DataElement(4, "Transaction Amount", "000000025000"));

        testMessage("TEST 3: DUPLICATE DATA ELEMENT", validator, message3);
    }

    private static void testMessage(
            String testName,
            ISO8583MessageValidator validator,
            ISO8583Message message) {

        System.out.println("\n" + testName);
        System.out.println("--------------------------------");

        List<String> errors = validator.validate(message);

        if (errors.isEmpty()) {
            System.out.println("VALIDATION PASSED");
        } else {
            for (String error : errors) {
                System.out.println("ERROR: " + error);
            }

            System.out.println("VALIDATION FAILED");
        }
    }
}