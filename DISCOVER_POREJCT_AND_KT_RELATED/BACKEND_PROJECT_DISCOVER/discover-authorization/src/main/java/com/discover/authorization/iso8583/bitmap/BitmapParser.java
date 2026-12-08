
package com.discover.authorization.iso8583.bitmap;

import java.util.ArrayList;
import java.util.List;

public class BitmapParser {

    // Convert hexadecimal Bitmap into binary
    public String hexToBinary(String hexBitmap) {

        if (hexBitmap == null || hexBitmap.isBlank()) {
            throw new IllegalArgumentException(
                    "Bitmap cannot be empty");
        }

        if (!hexBitmap.matches("[0-9A-Fa-f]+")) {
            throw new IllegalArgumentException(
                    "Bitmap must contain hexadecimal characters");
        }

        StringBuilder binary = new StringBuilder();

        for (int i = 0; i < hexBitmap.length(); i++) {

            int decimal = Integer.parseInt(
                    String.valueOf(hexBitmap.charAt(i)), 16);

            String binaryValue = String.format(
                    "%4s",
                    Integer.toBinaryString(decimal))
                    .replace(' ', '0');

            binary.append(binaryValue);
        }

        return binary.toString();
    }

    // Identify all Bitmap positions containing 1
    public List<Integer> getSetBitPositions(String binaryBitmap) {

        List<Integer> positions = new ArrayList<>();

        for (int i = 0; i < binaryBitmap.length(); i++) {

            if (binaryBitmap.charAt(i) == '1') {
                positions.add(i + 1);
            }
        }

        return positions;
    }

    // Convert Bitmap positions into Data Element numbers
    public List<Integer> getPresentDataElements(String binaryBitmap) {

        List<Integer> dataElements = new ArrayList<>();

        List<Integer> positions = getSetBitPositions(binaryBitmap);

        for (Integer position : positions) {

            if (position == 1) {
                continue;
            }

            dataElements.add(position);
        }

        return dataElements;
    }
}
