package com.discover.authorization.iso8583.parser;

import com.discover.authorization.iso8583.elements.FieldDefinition;

public class ISO8583MalformedDataTest {

    public static void main(String[] args) {

        ISO8583FieldReader reader = new ISO8583FieldReader();

        FieldDefinition pan = new FieldDefinition(
                2,
                "Primary Account Number",
                19,
                "LLVAR"
        );

        // Length prefix says 19, but only 5 characters remain
        String rawData = "19ABCDE";

        try {

            String value = reader.readField(
                    rawData,
                    0,
                    pan
            );

            System.out.println("Parsed value: " + value);

        } catch (IllegalArgumentException exception) {

            System.out.println(
                    "PARSING ERROR: " + exception.getMessage()
            );
        }
    }
}