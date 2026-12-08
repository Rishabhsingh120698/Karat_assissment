
package com.discover.authorization.iso8583.parser;

import java.util.List;

import com.discover.authorization.iso8583.bitmap.BitmapParser;
import com.discover.authorization.iso8583.elements.DataElement;
import com.discover.authorization.iso8583.elements.FieldDefinition;
import com.discover.authorization.iso8583.elements.FieldDefinitionRegistry;
import com.discover.authorization.iso8583.message.ISO8583Message;
import com.discover.authorization.iso8583.message.MTI;

public class ISO8583MessageParser {

    private final ISO8583FieldReader fieldReader =
            new ISO8583FieldReader();

    private final BitmapParser bitmapParser =
            new BitmapParser();

    private final FieldDefinitionRegistry registry =
            new FieldDefinitionRegistry();

    public ISO8583Message parseMessage(
            String mtiValue,
            String hexBitmap,
            String rawData) {

        // STEP 1: Validate input
        if (mtiValue == null || !mtiValue.matches("\\d{4}")) {
            throw new IllegalArgumentException(
                    "MTI must contain exactly four numeric digits");
        }

        if (hexBitmap == null
                || !hexBitmap.matches("[0-9A-Fa-f]{16}")) {
            throw new IllegalArgumentException(
                    "Primary Bitmap must contain exactly 16 hexadecimal characters");
        }

        if (rawData == null) {
            throw new IllegalArgumentException(
                    "Raw message data cannot be null");
        }

        // STEP 2: Create MTI and message
        MTI mti = new MTI(mtiValue);

        ISO8583Message message = new ISO8583Message(mti);

        message.setBitmap(hexBitmap);

        // STEP 3: Convert hexadecimal Bitmap into binary
        String binaryBitmap =
                bitmapParser.hexToBinary(hexBitmap);

        // STEP 4: Check whether secondary Bitmap is present
        if (binaryBitmap.charAt(0) == '1') {
            throw new IllegalArgumentException(
                    "Secondary Bitmap is not supported yet");
        }

        // STEP 5: Find the Data Elements present in Bitmap
        List<Integer> fieldNumbers =
                bitmapParser.getPresentDataElements(binaryBitmap);

        int cursor = 0;

        // STEP 6: Read each Data Element
        for (Integer fieldNumber : fieldNumbers) {

            FieldDefinition definition =
                    registry.getDefinition(fieldNumber);

            if (definition == null) {
                throw new IllegalArgumentException(
                        "No field definition found for DE" + fieldNumber);
            }

            String value = fieldReader.readField(
                    rawData,
                    cursor,
                    definition);

            DataElement element = new DataElement(
                    fieldNumber,
                    definition.getFieldName(),
                    value);

            message.addDataElement(element);

            // STEP 7: Move cursor to the next field
            int prefixLength = 0;

            if ("LLVAR".equalsIgnoreCase(
                    definition.getLengthType())) {

                prefixLength = 2;

            } else if ("LLLVAR".equalsIgnoreCase(
                    definition.getLengthType())) {

                prefixLength = 3;
            }

            cursor += prefixLength + value.length();
        }

        // STEP 8: Reject unconsumed trailing data
        if (cursor != rawData.length()) {
            throw new IllegalArgumentException(
                    "Unexpected trailing data found after parsing ISO8583 fields");
        }

        // STEP 9: Return the complete parsed message
        return message;
    }
}
