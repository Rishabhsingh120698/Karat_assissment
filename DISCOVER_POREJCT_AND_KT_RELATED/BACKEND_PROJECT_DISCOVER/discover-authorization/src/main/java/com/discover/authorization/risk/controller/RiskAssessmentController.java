package com.discover.authorization.risk.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.discover.authorization.risk.dto.RiskAssessmentRequest;
import com.discover.authorization.risk.dto.RiskAssessmentResponse;
import com.discover.authorization.risk.service.RiskAssessmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/risk")
@Validated
public class RiskAssessmentController {

    private final RiskAssessmentService riskAssessmentService;

    public RiskAssessmentController(RiskAssessmentService riskAssessmentService) {
        this.riskAssessmentService = riskAssessmentService;
    }

    @PostMapping("/assess")
    public ResponseEntity<RiskAssessmentResponse> assess(
            @Valid @RequestBody RiskAssessmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(riskAssessmentService.assess(request));
    }

    @GetMapping("/assessments/{id}")
    public ResponseEntity<RiskAssessmentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(riskAssessmentService.getById(id));
    }

    @GetMapping("/assessments")
    public ResponseEntity<Page<RiskAssessmentResponse>> getAssessments(
            @RequestParam(required = false) Long cardId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
        }
        return ResponseEntity.ok(riskAssessmentService.getAssessments(
                cardId, PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "assessedAt"))));
    }
}
