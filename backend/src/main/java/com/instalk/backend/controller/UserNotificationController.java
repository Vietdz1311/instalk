package com.instalk.backend.controller;

import com.instalk.backend.dto.UserNotificationResponse;
import com.instalk.backend.service.UserNotificationService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class UserNotificationController {

  private final UserNotificationService userNotificationService;

  // GET /api/notifications
  @GetMapping
  public ResponseEntity<List<UserNotificationResponse>> getUserNotifications(
      Authentication authentication) {
    String email = authentication.getName();
    return ResponseEntity.ok(userNotificationService.getUserNotifications(email));
  }

  // PATCH /api/notifications/{id}/read
  @PatchMapping("/{id}/read")
  public ResponseEntity<UserNotificationResponse> markAsRead(
      @PathVariable Long id, Authentication authentication) {
    String email = authentication.getName();
    return ResponseEntity.ok(userNotificationService.markAsRead(id, email));
  }

  // POST /api/notifications/read-all
  @PostMapping("/read-all")
  public ResponseEntity<?> markAllAsRead(Authentication authentication) {
    String email = authentication.getName();
    userNotificationService.markAllAsRead(email);
    return ResponseEntity.ok(Map.of("message", "Đã đánh dấu tất cả thông báo là đã đọc."));
  }
}
