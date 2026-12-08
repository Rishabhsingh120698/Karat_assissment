package com.discover.authorization.merchantportal.controller;
import org.springframework.http.HttpStatus; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid;
import com.discover.authorization.merchantportal.dto.*; import com.discover.authorization.merchantportal.service.MerchantPortalService;
@RestController @RequestMapping("/api/admin/merchant-users")
public class MerchantUserAdminController {
 private final MerchantPortalService service; public MerchantUserAdminController(MerchantPortalService service){this.service=service;}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public MerchantUserMappingResponse map(@Valid @RequestBody MerchantUserMappingRequest request){return service.mapUser(request);}
}
