package com.discover.authorization.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import com.discover.authorization.dto.PostCaptureReversalRequest;
import com.discover.authorization.dto.PostCaptureReversalResponse;
import com.discover.authorization.service.PostCaptureReversalService;

@RestController
@RequestMapping("/api")
public class PostCaptureReversalController {
    private final PostCaptureReversalService reversalService;
    public PostCaptureReversalController(PostCaptureReversalService reversalService) { this.reversalService = reversalService; }

    @PostMapping("/captured-payments/{authorizationTransactionId}/reversals")
    @ResponseStatus(HttpStatus.CREATED)
    public PostCaptureReversalResponse reverse(@PathVariable Long authorizationTransactionId,
            @Valid @RequestBody PostCaptureReversalRequest request) {
        return reversalService.reverseCapturedPayment(authorizationTransactionId, request);
    }

    @GetMapping("/post-capture-reversals/{reversalId}")
    public PostCaptureReversalResponse get(@PathVariable Long reversalId) { return reversalService.getReversal(reversalId); }

    @GetMapping("/captured-payments/{authorizationTransactionId}/reversals")
    public List<PostCaptureReversalResponse> history(@PathVariable Long authorizationTransactionId) {
        return reversalService.getReversalsForAuthorization(authorizationTransactionId);
    }
}
