
package com.discover.authorization.iso8583.message;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.discover.authorization.iso8583.bitmap.BitmapParser;
import com.discover.authorization.iso8583.elements.DataElement;
import com.discover.authorization.iso8583.elements.FieldDefinition;
import com.discover.authorization.iso8583.elements.FieldDefinitionRegistry;

public class ISO8583MessageValidator {

    private final BitmapParser bitmapParser = new BitmapParser();

    private final FieldDefinitionRegistry registry =
            new FieldDefinitionRegistry();

    // Main validation method
    public List<String> validate(ISO8583Message message) {

        List<String> errors = new ArrayList<>();

        if (message == null) {
            errors.add("ISO8583 message cannot be null");
            return errors;
        }

        // 1. Validate MTI
        if (message.getMti() == null
                || message.getMti().getValue() == null
                || !message.getMti().getValue().matches("\\d{4}")) {

            errors.add("MTI must contain exactly four numeric digits");
        }

        // 2. Validate primary Bitmap
        String bitmap = message.getBitmap();

        if (bitmap == null || !bitmap.matches("[0-9A-Fa-f]{16}")) {

            errors.add("Primary Bitmap must contain exactly 16 hexadecimal characters");
            return errors;
        }

        String binaryBitmap = bitmapParser.hexToBinary(bitmap);

        // We currently support primary Bitmap only
        if (binaryBitmap.charAt(0) == '1') {
            errors.add("Secondary Bitmap is not supported yet");
            return errors;
        }

        // 3. Validate missing fields
        for (Integer field : findMissingElements(message)) {
            errors.add("Missing Data Element: DE" + field);
        }

        // 4. Validate unexpected fields
        for (Integer field : findUnexpectedElements(message)) {
            errors.add("Unexpected Data Element: DE" + field);
        }

        // 5. Validate duplicate fields
        for (Integer field : findDuplicateElements(message)) {
            errors.add("Duplicate Data Element: DE" + field);
        }

        // 6. Validate field definitions and lengths
        for (DataElement element : message.getDataElements()) {

            FieldDefinition definition =
                    registry.getDefinition(element.getElementNumber());

            if (definition == null) {
                continue;
            }

            String value = element.getValue();

            if (value == null) {
                errors.add("Value cannot be null for DE"
                        + element.getElementNumber());
                continue;
            }

            if ("FIXED".equalsIgnoreCase(definition.getLengthType())
                    && value.length() != definition.getMaxLength()) {

                errors.add("Invalid fixed length for DE"
                        + element.getElementNumber());

            } else if (value.length() > definition.getMaxLength()) {

                errors.add("Maximum length exceeded for DE"
                        + element.getElementNumber());
            }
        }

        return errors;
    }

    public List<Integer> findMissingElements(ISO8583Message message) {

        List<Integer> expectedElements =
                bitmapParser.getPresentDataElements(
                        bitmapParser.hexToBinary(message.getBitmap()));

        Set<Integer> actualElements = new HashSet<>();

        for (DataElement element : message.getDataElements()) {
            actualElements.add(element.getElementNumber());
        }

        List<Integer> missingElements = new ArrayList<>();

        for (Integer expected : expectedElements) {
            if (!actualElements.contains(expected)) {
                missingElements.add(expected);
            }
        }

        return missingElements;
    }

    public List<Integer> findUnexpectedElements(ISO8583Message message) {

        List<Integer> expectedElements =
                bitmapParser.getPresentDataElements(
                        bitmapParser.hexToBinary(message.getBitmap()));

        Set<Integer> expectedSet = new HashSet<>(expectedElements);

        List<Integer> unexpectedElements = new ArrayList<>();

        for (DataElement element : message.getDataElements()) {

            int number = element.getElementNumber();

            if (!expectedSet.contains(number)
                    && !unexpectedElements.contains(number)) {

                unexpectedElements.add(number);
            }
        }

        return unexpectedElements;
    }

    public List<Integer> findDuplicateElements(ISO8583Message message) {

        Set<Integer> seen = new HashSet<>();
        Set<Integer> duplicates = new HashSet<>();

        for (DataElement element : message.getDataElements()) {

            int number = element.getElementNumber();

            if (!seen.add(number)) {
                duplicates.add(number);
            }
        }

        return new ArrayList<>(duplicates);
    }

    public boolean isValid(ISO8583Message message) {
        return validate(message).isEmpty();
    }
}
