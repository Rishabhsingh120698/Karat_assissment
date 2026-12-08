
package com.discover.authorization.iso8583.parser;

import com.discover.authorization.iso8583.elements.FieldDefinition;

public class ISO8583FieldReaderTest {

    public static void main(String[] args) {

        ISO8583FieldReader reader = new ISO8583FieldReader();

        // TEST 1: FIXED
        FieldDefinition processingCode = new FieldDefinition(
                3, "Processing Code", 6, "FIXED"
        );

        String fixedValue = reader.readField(
                "000000", 0, processingCode
        );

        System.out.println("FIXED: " + fixedValue);

        // TEST 2: LLVAR
        FieldDefinition pan = new FieldDefinition(
                2, "Primary Account Number", 19, "LLVAR"
        );

        String llvarValue = reader.readField(
                "164111111111111111", 0, pan
        );

        System.out.println("LLVAR: " + llvarValue);

        // TEST 3: LLLVAR
        FieldDefinition additionalData = new FieldDefinition(
                48, "Additional Data", 999, "LLLVAR"
        );

        String lllvarValue = reader.readField(
                "012HELLO WORLD!", 0, additionalData
        );

        System.out.println("LLLVAR: " + lllvarValue);
    }
}
