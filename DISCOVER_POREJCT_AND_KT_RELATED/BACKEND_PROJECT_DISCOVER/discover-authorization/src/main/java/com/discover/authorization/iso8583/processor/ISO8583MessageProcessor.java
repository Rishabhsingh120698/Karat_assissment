
package com.discover.authorization.iso8583.processor;

import java.util.List;

import org.springframework.stereotype.Component;

import com.discover.authorization.iso8583.message.ISO8583Message;
import com.discover.authorization.iso8583.message.ISO8583MessageValidator;
import com.discover.authorization.iso8583.parser.ISO8583MessageParser;

@Component
public class ISO8583MessageProcessor {

    private final ISO8583MessageParser parser;
    private final ISO8583MessageValidator validator;

    public ISO8583MessageProcessor() {
        this.parser = new ISO8583MessageParser();
        this.validator = new ISO8583MessageValidator();
    }

    public ISO8583Message process(
            String mti,
            String bitmap,
            String rawData) {

        // Step 1: Parse the message
        ISO8583Message message =
                parser.parseMessage(mti, bitmap, rawData);

        // Step 2: Validate the message
        List<String> errors = validator.validate(message);

        // Step 3: Reject invalid messages
        if (!errors.isEmpty()) {

            StringBuilder errorMessage = new StringBuilder();

            errorMessage.append(
                    "ISO8583 message validation failed: ");

            for (String error : errors) {
                errorMessage.append(error).append("; ");
            }

            throw new IllegalArgumentException(
                    errorMessage.toString());
        }

        // Step 4: Return validated message
        return message;
    }
}
