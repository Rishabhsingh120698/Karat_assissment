package com.discover.authorization.notification.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import com.discover.authorization.notification.dto.*;
import com.discover.authorization.notification.entity.NotificationStatus;
import com.discover.authorization.notification.service.NotificationService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/notifications")
@Validated
public class NotificationController {
 private final NotificationService service;
 public NotificationController(NotificationService service){this.service=service;}

 @PostMapping
 public ResponseEntity<NotificationResponse> publish(@Valid @RequestBody PublishNotificationRequest r,Authentication auth){
  return ResponseEntity.status(HttpStatus.CREATED).body(service.publish(r,auth.getName()));
 }
 @GetMapping("/inbox")
 public ResponseEntity<Page<NotificationResponse>> inbox(@RequestParam(required=false) NotificationStatus status,
  @RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,Authentication auth){
  validate(page,size);return ResponseEntity.ok(service.inbox(auth.getName(),status,PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"))));
 }
 @GetMapping("/unread-count")
 public ResponseEntity<Long> unreadCount(Authentication auth){return ResponseEntity.ok(service.unreadCount(auth.getName()));}
 @PatchMapping("/{id}/read")
 public ResponseEntity<NotificationResponse> markRead(@PathVariable Long id,Authentication auth){return ResponseEntity.ok(service.markRead(id,auth.getName()));}
 @GetMapping("/events")
 public ResponseEntity<Page<NotificationEventResponse>> events(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size){
  validate(page,size);return ResponseEntity.ok(service.events(PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"createdAt"))));
 }
 private void validate(int p,int s){if(p<0||s<1||s>100)throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");}
}
