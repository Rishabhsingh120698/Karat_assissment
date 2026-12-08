
package com.discover.authorization.iso8583.message;

import java.util.List;

import com.discover.authorization.iso8583.bitmap.BitmapParser;
import com.discover.authorization.iso8583.elements.DataElement;

public class ISO8583MessageTest {

    public static void main(String[] args) {

        // Step 1: Create MTI
        MTI mti = new MTI("1100");

        // Step 2: Create ISO8583 message
        ISO8583Message message = new ISO8583Message(mti);

        // Step 3: Set Bitmap
        String hexBitmap = "7230001102C00000";
        message.setBitmap(hexBitmap);

        // Step 4: Parse Bitmap
        BitmapParser parser = new BitmapParser();

        String binaryBitmap = parser.hexToBinary(hexBitmap);

        List<Integer> presentElements =
                parser.getPresentDataElements(binaryBitmap);

        // Step 5: Add Data Elements
        message.addDataElement(
                new DataElement(2, "PAN", "TEST_CARD_NUMBER")
        );

        message.addDataElement(
                new DataElement(3, "Processing Code", "000000")
        );

        message.addDataElement(
                new DataElement(4, "Transaction Amount", "000000025000")
        );

        // Step 6: Display message
        message.displayMessage();

        // Step 7: Display Bitmap information
        System.out.println("\nBITMAP ANALYSIS");
        System.out.println("----------------------------");

        System.out.println("Binary Bitmap: " + binaryBitmap);

        System.out.println("Present Data Elements: " + presentElements);
    }
}
