
package com.discover.authorization.iso8583.elements;

public class FieldDefinitionTest {

    public static void main(String[] args) {

        // Fixed-length field
        FieldDefinition processingCode =
                new FieldDefinition(
                        3,
                        "Processing Code",
                        6,
                        "FIXED"
                );

        // Variable-length field
        FieldDefinition pan =
                new FieldDefinition(
                        2,
                        "Primary Account Number",
                        19,
                        "LLVAR"
                );

        // Display definitions
        System.out.println("ISO8583 FIELD DEFINITIONS");
        System.out.println("--------------------------------");

        System.out.println(processingCode);
        System.out.println(pan);
    }
}
