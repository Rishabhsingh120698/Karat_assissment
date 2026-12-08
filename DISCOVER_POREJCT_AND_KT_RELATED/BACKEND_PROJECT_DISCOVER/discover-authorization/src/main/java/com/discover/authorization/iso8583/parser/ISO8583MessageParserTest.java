
package com.discover.authorization.iso8583.parser;

import com.discover.authorization.iso8583.message.ISO8583Message;

public class ISO8583MessageParserTest {

    public static void main(String[] args) {

        // MTI
        String mti = "1100";

        // Bitmap containing DE2, DE3 and DE4
        String bitmap = "7000000000000000";

        // Field values in Bitmap order
        String rawData =
                "161234567890123456"
                + "000000"
                + "000000025000";

        // Create parser
        ISO8583MessageParser parser =
                new ISO8583MessageParser();

        // Parse complete message
        ISO8583Message message =
                parser.parseMessage(mti, bitmap, rawData);

        // Display complete message
        message.displayMessage();
    }
}
