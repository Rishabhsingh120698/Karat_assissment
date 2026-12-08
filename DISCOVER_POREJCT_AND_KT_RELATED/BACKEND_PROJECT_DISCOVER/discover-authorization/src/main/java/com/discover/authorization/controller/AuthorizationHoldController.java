package com.discover.authorization.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.discover.authorization.dto.AuthorizationHoldResponse;
import com.discover.authorization.dto.AvailableBalanceResponse;
import com.discover.authorization.service.AuthorizationHoldService;

@RestController
@RequestMapping("/api")
public class AuthorizationHoldController {

    private final AuthorizationHoldService holdService;

    public AuthorizationHoldController(AuthorizationHoldService holdService) {
        this.holdService = holdService;
    }

    @GetMapping("/authorization-holds/{holdId}")
    public ResponseEntity<AuthorizationHoldResponse> getHold(@PathVariable Long holdId) {
        return ResponseEntity.ok(holdService.getHold(holdId));
    }

    @GetMapping("/accounts/{accountId}/authorization-holds")
    public ResponseEntity<List<AuthorizationHoldResponse>> getAccountHolds(
            @PathVariable Long accountId) {
        return ResponseEntity.ok(holdService.getHoldsForAccount(accountId));
    }

    @GetMapping("/accounts/{accountId}/available-balance")
    public ResponseEntity<AvailableBalanceResponse> getAvailableBalance(
            @PathVariable Long accountId) {
        return ResponseEntity.ok(holdService.getAvailableBalance(accountId));
    }

    @PostMapping("/authorization-holds/{holdId}/capture")
    public ResponseEntity<AuthorizationHoldResponse> capture(@PathVariable Long holdId) {
        return ResponseEntity.ok(holdService.captureHold(holdId));
    }

    @PostMapping("/authorization-holds/{holdId}/release")
    public ResponseEntity<AuthorizationHoldResponse> release(@PathVariable Long holdId) {
        return ResponseEntity.ok(holdService.releaseHold(holdId));
    }
}
