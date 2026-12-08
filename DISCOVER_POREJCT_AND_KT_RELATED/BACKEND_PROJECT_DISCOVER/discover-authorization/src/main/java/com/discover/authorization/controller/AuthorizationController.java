
package com.discover.authorization.controller;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.discover.authorization.dto.AuthorizationRequest;
import com.discover.authorization.dto.AuthorizationResponse;
import com.discover.authorization.service.AuthorizationService;

@RestController
@RequestMapping("/api/authorizations")
public class AuthorizationController {

    private final AuthorizationService authorizationService;

    public AuthorizationController(
            AuthorizationService authorizationService) {

        this.authorizationService = authorizationService;
    }

    @PostMapping
    public ResponseEntity<AuthorizationResponse> authorize(
            @Valid @RequestBody AuthorizationRequest request) {

        AuthorizationResponse response =
                authorizationService.authorize(request);

        return ResponseEntity.ok(response);
    }
}
