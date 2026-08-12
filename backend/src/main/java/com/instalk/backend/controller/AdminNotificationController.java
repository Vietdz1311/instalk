package com.instalk.backend.controller;

import com.instalk.backend.dto.admin.CreateNotificationRequest;
import com.instalk.backend.dto.admin.PageResponse;
import com.instalk.backend.dto.admin.SystemNotificationResponse;
import com.instalk.backend.dto.admin.UpdateNotificationRequest;
import com.instalk.backend.service.AdminNotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/notifications")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminNotificationController {

  private final AdminNotificationService adminNotificationService;

  // GET /api/admin/notifications?keyword=&type=&status=&page=0&size=10
  @GetMapping
  public ResponseEntity<PageResponse<SystemNotificationResponse>> getNotifications(
      @RequestParam(required = false, defaultValue = "") String keyword,
      @RequestParam(required = false, defaultValue = "") String type,
      @RequestParam(required = false, defaultValue = "") String status,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ResponseEntity.ok(
        adminNotificationService.getNotifications(keyword, type, status, page, size));
  }

  // POST /api/admin/notifications
  @PostMapping
  public ResponseEntity<SystemNotificationResponse> createNotification(
      @Valid @RequestBody CreateNotificationRequest req, Authentication authentication) {
    String adminEmail = authentication.getName();
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(adminNotificationService.createNotification(req, adminEmail));
  }

  // PUT /api/admin/notifications/{id}
  @PutMapping("/{id}")
  public ResponseEntity<SystemNotificationResponse> updateNotification(
      @PathVariable Long id, @Valid @RequestBody UpdateNotificationRequest req) {
    return ResponseEntity.ok(adminNotificationService.updateNotification(id, req));
  }

  // PATCH /api/admin/notifications/{id}/archive
  @PatchMapping("/{id}/archive")
  public ResponseEntity<SystemNotificationResponse> archiveNotification(@PathVariable Long id) {
    return ResponseEntity.ok(adminNotificationService.archiveNotification(id));
  }
}
