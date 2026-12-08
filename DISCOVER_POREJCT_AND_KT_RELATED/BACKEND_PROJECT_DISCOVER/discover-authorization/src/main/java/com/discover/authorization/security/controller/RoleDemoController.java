package com.discover.authorization.security.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.security.dto.UserProfileResponse;
import com.discover.authorization.security.service.AuthService;

@RestController
public class RoleDemoController {

    private final AuthService authService;

    public RoleDemoController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/api/merchant/profile")
    public ResponseEntity<UserProfileResponse> merchantProfile(Authentication authentication) {
        return ResponseEntity.ok(authService.getProfile(authentication.getName()));
    }

    @GetMapping("/api/operations/profile")
    public ResponseEntity<UserProfileResponse> operationsProfile(Authentication authentication) {
        return ResponseEntity.ok(authService.getProfile(authentication.getName()));
    }
}
