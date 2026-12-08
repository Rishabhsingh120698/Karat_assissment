
package com.discover.authorization.iso8583.message;

import java.util.List;

import com.discover.authorization.iso8583.elements.DataElement;

public class ISO8583MessageValidatorTest {

    public static void main(String[] args) {

        ISO8583Message message =
                new ISO8583Message(new MTI("1100"));

        // Bitmap declares DE2, DE3 and DE4
        message.setBitmap("7000000000000000");

        // Actual Data Elements
        message.addDataElement(
                new DataElement(2, "PAN", "TEST_CARD_NUMBER")
        );

        message.addDataElement(
                new DataElement(3, "Processing Code", "000000")
        );

        message.addDataElement(
                new DataElement(4, "Transaction Amount", "000000025000")
        );

        // Unexpected field: DE55
        message.addDataElement(
                new DataElement(55, "ICC Data", "TEST_ICC_DATA")
        );

        // Duplicate field: DE3
        message.addDataElement(
                new DataElement(3, "Processing Code", "000000")
        );

        ISO8583MessageValidator validator =
                new ISO8583MessageValidator();

        List<Integer> missing =
                validator.findMissingElements(message);

        List<Integer> unexpected =
                validator.findUnexpectedElements(message);

        List<Integer> duplicates =
                validator.findDuplicateElements(message);

        System.out.println("MISSING ELEMENTS: " + missing);
        System.out.println("UNEXPECTED ELEMENTS: " + unexpected);
        System.out.println("DUPLICATE ELEMENTS: " + duplicates);

        System.out.println("\nMESSAGE VALIDATION: "
                + (validator.isValid(message) ? "PASSED" : "FAILED"));
    }
}
