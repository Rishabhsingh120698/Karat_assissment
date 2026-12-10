package com.discover.authorization.merchantportal.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.discover.authorization.merchantportal.dto.MerchantUserMappingRequest;
import com.discover.authorization.merchantportal.dto.MerchantUserMappingResponse;
import com.discover.authorization.merchantportal.service.MerchantPortalService;

@RestController
@RequestMapping("/api/admin/merchant-users")
public class MerchantUserAdminController {
    private final MerchantPortalService service;
    public MerchantUserAdminController(MerchantPortalService service) { this.service = service; }

    @GetMapping
    public List<MerchantUserMappingResponse> list() { return service.allMappings(); }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MerchantUserMappingResponse map(@Valid @RequestBody MerchantUserMappingRequest request) {
        return service.mapUser(request);
    }
}
