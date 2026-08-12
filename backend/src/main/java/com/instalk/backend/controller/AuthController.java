package com.instalk.backend.controller;

import com.instalk.backend.dto.*;
import com.instalk.backend.entity.User;
import com.instalk.backend.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final AuthService authService;

  @PostMapping("/register")
  public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
    User user = authService.register(request);
    return ResponseEntity.ok(user);
  }

  @PostMapping("/login")
  public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
    LoginResponse response = authService.login(request);
    return ResponseEntity.ok(response);
  }

  /** Login or register with Google ID token. */
  @PostMapping("/google")
  public ResponseEntity<LoginResponse> google(@Valid @RequestBody GoogleAuthRequest request) {
    return ResponseEntity.ok(authService.loginOrRegisterWithGoogle(request.getIdToken()));
  }

  @PostMapping("/forgot-password")
  public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
    authService.forgotPassword(request);
    return ResponseEntity.ok(
        java.util.Map.of("message", "Mật khẩu mới đã được gửi thành công về Email của bạn."));
  }

  // ==================== PROFILE (request login) ====================

  @GetMapping("/me")
  public ResponseEntity<UserProfileResponse> getCurrentUser(Authentication authentication) {
    String email = authentication.getName(); // JwtAuthFilter set email làm principal
    return ResponseEntity.ok(UserProfileResponse.from(authService.getCurrentUser(email)));
  }

  @PutMapping("/me")
  public ResponseEntity<UserProfileResponse> updateProfile(
      Authentication authentication, @Valid @RequestBody UpdateProfileRequest request) {

    String email = authentication.getName();
    User updated = authService.updateUsername(email, request);
    return ResponseEntity.ok(UserProfileResponse.from(updated));
  }

  @PutMapping("/me/password")
  public ResponseEntity<?> changePassword(
      Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {

    String email = authentication.getName();
    authService.changePassword(email, request);
    return ResponseEntity.ok(java.util.Map.of("message", "Đổi mật khẩu thành công"));
  }
}
