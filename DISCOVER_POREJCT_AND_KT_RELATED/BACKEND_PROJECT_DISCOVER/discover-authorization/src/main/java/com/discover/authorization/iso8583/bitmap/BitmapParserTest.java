
package com.discover.authorization.iso8583.bitmap;

import java.util.List;

public class BitmapParserTest {

    public static void main(String[] args) {

        BitmapParser parser = new BitmapParser();

        String hexBitmap = "7230001102C00000";

        // Convert hexadecimal to binary
        String binaryBitmap = parser.hexToBinary(hexBitmap);

        // Identify present Data Elements
        List<Integer> dataElements =
                parser.getPresentDataElements(binaryBitmap);

        System.out.println("Original Bitmap: " + hexBitmap);

        System.out.println("Binary Bitmap: " + binaryBitmap);

        System.out.println("\nPresent Data Elements:");

        for (Integer element : dataElements) {
            System.out.println("DE" + element);
        }
    }
}
