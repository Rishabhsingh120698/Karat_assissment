package com.discover.authorization.alerts.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.discover.authorization.alerts.dto.*;
import com.discover.authorization.alerts.entity.CustomerAlertPreference;
import com.discover.authorization.alerts.entity.AlertTemplate;
import com.discover.authorization.alerts.service.CustomerAlertService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customer-alerts")
@Validated
public class CustomerAlertController {
 private final CustomerAlertService service;
 public CustomerAlertController(CustomerAlertService service){this.service=service;}
 @GetMapping("/preferences")
 public ResponseEntity<List<CustomerAlertPreference>> preferences(Authentication a){return ResponseEntity.ok(service.preferences(a.getName()));}
 @PutMapping("/preferences")
 public ResponseEntity<CustomerAlertPreference> savePreference(@Valid @RequestBody PreferenceRequest r,Authentication a){return ResponseEntity.ok(service.savePreference(a.getName(),r));}
 @PostMapping("/templates")
 public ResponseEntity<AlertTemplate> saveTemplate(@Valid @RequestBody TemplateRequest r){return ResponseEntity.status(HttpStatus.CREATED).body(service.saveTemplate(r));}
 @PostMapping("/trigger")
 public ResponseEntity<String> trigger(@Valid @RequestBody AlertTriggerRequest r,Authentication a){return ResponseEntity.status(HttpStatus.CREATED).body(service.trigger(r,a.getName()));}
}
