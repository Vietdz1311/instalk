package com.instalk.backend.controller;

import com.instalk.backend.dto.admin.*;
import com.instalk.backend.service.AdminUserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/users")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminUserController {

  private final AdminUserService adminUserService;

  @GetMapping
  public ResponseEntity<PageResponse<UserResponse>> getUsers(
      @RequestParam(required = false, defaultValue = "") String keyword,
      @RequestParam(required = false, defaultValue = "") String status,
      @RequestParam(required = false, defaultValue = "") String role,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "10") int size) {
    return ResponseEntity.ok(adminUserService.getUsers(keyword, status, role, page, size));
  }

  // GET /api/admin/users/{id}
  @GetMapping("/{id}")
  public ResponseEntity<UserResponse> getUser(@PathVariable Long id) {
    return ResponseEntity.ok(adminUserService.getUser(id));
  }

  // UC-08: Create user — POST /api/admin/users
  @PostMapping
  public ResponseEntity<UserResponse> createUser(@Valid @RequestBody AdminCreateUserRequest req) {
    return ResponseEntity.status(HttpStatus.CREATED).body(adminUserService.createUser(req));
  }

  // UC-09: Edit information — PUT /api/admin/users/{id}
  @PutMapping("/{id}")
  public ResponseEntity<UserResponse> updateUser(
      @PathVariable Long id, @Valid @RequestBody UpdateUserRequest req) {
    return ResponseEntity.ok(adminUserService.updateUser(id, req));
  }

  // UC-09: Lock user — PATCH /api/admin/users/{id}/lock
  @PatchMapping("/{id}/lock")
  public ResponseEntity<UserResponse> lockUser(@PathVariable Long id) {
    return ResponseEntity.ok(adminUserService.lockUser(id));
  }

  // UC-09: Unlock user — PATCH /api/admin/users/{id}/unlock
  @PatchMapping("/{id}/unlock")
  public ResponseEntity<UserResponse> unlockUser(@PathVariable Long id) {
    return ResponseEntity.ok(adminUserService.unlockUser(id));
  }
}
