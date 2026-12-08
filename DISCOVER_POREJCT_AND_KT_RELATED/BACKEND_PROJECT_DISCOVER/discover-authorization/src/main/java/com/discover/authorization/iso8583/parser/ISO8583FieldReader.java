
package com.discover.authorization.iso8583.parser;

import com.discover.authorization.iso8583.elements.FieldDefinition;

public class ISO8583FieldReader {

    public String readField(
            String rawMessage,
            int currentPosition,
            FieldDefinition definition) {

        if (rawMessage == null || definition == null) {
            throw new IllegalArgumentException(
                    "Raw message and field definition cannot be null");
        }

        if (currentPosition < 0
                || currentPosition > rawMessage.length()) {
            throw new IllegalArgumentException(
                    "Invalid field starting position");
        }

        int fieldLength;
        int valueStart;

        String lengthType = definition.getLengthType();

        // FIXED
        if ("FIXED".equalsIgnoreCase(lengthType)) {

            fieldLength = definition.getMaxLength();
            valueStart = currentPosition;

        }

        // LLVAR
        else if ("LLVAR".equalsIgnoreCase(lengthType)) {

            fieldLength = readLengthPrefix(
                    rawMessage, currentPosition, 2);

            valueStart = currentPosition + 2;

        }

        // LLLVAR
        else if ("LLLVAR".equalsIgnoreCase(lengthType)) {

            fieldLength = readLengthPrefix(
                    rawMessage, currentPosition, 3);

            valueStart = currentPosition + 3;

        }

        else {
            throw new IllegalArgumentException(
                    "Unsupported field length type: " + lengthType);
        }

        // Check maximum allowed length
        if (fieldLength > definition.getMaxLength()) {
            throw new IllegalArgumentException(
                    "Field length exceeds maximum allowed length");
        }

        // Check available data
        if (rawMessage.length() - valueStart < fieldLength) {
            throw new IllegalArgumentException(
                    "Incomplete field value");
        }

        int valueEnd = valueStart + fieldLength;

        return rawMessage.substring(valueStart, valueEnd);
    }

    private int readLengthPrefix(
            String rawMessage,
            int currentPosition,
            int prefixLength) {

        if (rawMessage.length() - currentPosition < prefixLength) {
            throw new IllegalArgumentException(
                    "Incomplete length prefix");
        }

        String prefix = rawMessage.substring(
                currentPosition,
                currentPosition + prefixLength);

        if (!prefix.matches("\\d{" + prefixLength + "}")) {
            throw new IllegalArgumentException(
                    "Invalid length prefix");
        }

        return Integer.parseInt(prefix);
    }
}
