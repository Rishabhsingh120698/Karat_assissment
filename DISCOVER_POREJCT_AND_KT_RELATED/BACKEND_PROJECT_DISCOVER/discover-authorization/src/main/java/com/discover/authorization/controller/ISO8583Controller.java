
package com.discover.authorization.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import com.discover.authorization.iso8583.message.ISO8583Message;
import com.discover.authorization.iso8583.processor.ISO8583MessageProcessor;

@RestController
@RequestMapping("/api/iso8583")
public class ISO8583Controller {

    private final ISO8583MessageProcessor processor;

    // Constructor injection
    public ISO8583Controller(ISO8583MessageProcessor processor) {
        this.processor = processor;
    }

    @PostMapping("/process")
    public ISO8583Message processMessage(
            @Valid @RequestBody ISO8583Request request) {

        return processor.process(
                request.getMti(),
                request.getBitmap(),
                request.getRawData()
        );
    }
}
