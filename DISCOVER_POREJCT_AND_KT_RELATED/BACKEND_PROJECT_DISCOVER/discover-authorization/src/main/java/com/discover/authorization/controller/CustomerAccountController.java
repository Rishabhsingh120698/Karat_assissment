
package com.discover.authorization.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.discover.authorization.dto.AccountResponse;
import com.discover.authorization.service.AccountService;

@RestController
@RequestMapping("/api/customers")
public class CustomerAccountController {

    private final AccountService accountService;

    public CustomerAccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/{customerId}/accounts")
    public ResponseEntity<List<AccountResponse>> getAccountsByCustomerId(
            @PathVariable Long customerId) {

        return ResponseEntity.ok(
                accountService.getAccountsByCustomerId(customerId));
    }
}
