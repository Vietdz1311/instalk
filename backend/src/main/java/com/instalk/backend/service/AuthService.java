package com.instalk.backend.service;

import com.instalk.backend.config.GoogleTokenVerifier;
import com.instalk.backend.config.JwtUtil;
import com.instalk.backend.dto.*;
import com.instalk.backend.entity.User;
import com.instalk.backend.exception.PasswordResetCooldownException;
import com.instalk.backend.repository.UserRepository;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final JwtUtil jwtUtil;
  private final GoogleTokenVerifier googleTokenVerifier;
  private final EmailService emailService;
  private final PasswordResetRateLimitService rateLimitService;

  private String generateRandomPassword() {
    String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    SecureRandom random = new SecureRandom();
    StringBuilder sb = new StringBuilder(10);
    for (int i = 0; i < 10; i++) {
      sb.append(chars.charAt(random.nextInt(chars.length())));
    }
    return sb.toString();
  }

  public User register(RegisterRequest request) {
    if (userRepository.existsByEmail(request.getEmail())) {
      throw new IllegalArgumentException("Email is already registered");
    }

    User user = new User();
    user.setUsername(request.getUsername());
    user.setEmail(request.getEmail());
    user.setPasswordHash(passwordEncoder.encode(request.getPassword()));

    return userRepository.save(user);
  }

  public LoginResponse login(LoginRequest request) {
    User user =
        userRepository
            .findByEmail(request.getEmail())
            .orElseThrow(() -> new IllegalArgumentException("Incorrect email or password"));

    assertActive(user);

    if (user.getPasswordHash() == null
        || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
      throw new IllegalArgumentException("Incorrect email or password");
    }

    return toLoginResponse(user);
  }

  /**
   * Login or register with a Google ID token (one endpoint for both). Links Google to an existing
   * email account when found.
   */
  @Transactional
  public LoginResponse loginOrRegisterWithGoogle(String idToken) {
    GoogleTokenVerifier.GoogleProfile profile = googleTokenVerifier.verifyIdOrAccessToken(idToken);

    User user =
        userRepository
            .findByGoogleId(profile.googleId())
            .or(() -> userRepository.findByEmail(profile.email()))
            .orElseGet(() -> createGoogleUser(profile));

    if (user.getGoogleId() == null) {
      user.setGoogleId(profile.googleId());
    }
    if (profile.pictureUrl() != null && !profile.pictureUrl().isBlank()) {
      user.setAvatarUrl(profile.pictureUrl());
    }
    user = userRepository.save(user);

    assertActive(user);
    return toLoginResponse(user);
  }

  private User createGoogleUser(GoogleTokenVerifier.GoogleProfile profile) {
    User user = new User();
    user.setGoogleId(profile.googleId());
    user.setEmail(profile.email());
    user.setUsername(uniqueUsernameFrom(profile));
    user.setAvatarUrl(profile.pictureUrl());
    // passwordHash left null — Google-only account
    return user;
  }

  private String uniqueUsernameFrom(GoogleTokenVerifier.GoogleProfile profile) {
    String base =
        profile.name() != null && !profile.name().isBlank()
            ? profile.name().replaceAll("[^a-zA-Z0-9._]", "").toLowerCase(Locale.ROOT)
            : profile
                .email()
                .substring(0, profile.email().indexOf('@'))
                .replaceAll("[^a-zA-Z0-9._]", "")
                .toLowerCase(Locale.ROOT);

    if (base.length() < 3) {
      base = "user" + base;
    }
    if (base.length() > 40) {
      base = base.substring(0, 40);
    }

    String candidate = base;
    int attempt = 0;
    while (userRepository.existsByUsername(candidate)) {
      attempt++;
      String suffix = String.valueOf(attempt);
      candidate =
          base.substring(0, Math.min(base.length(), 50 - suffix.length() - 1)) + "_" + suffix;
      if (attempt > 50) {
        candidate = "user_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        break;
      }
    }
    return candidate;
  }

  private void assertActive(User user) {
    if (user.getStatus() == User.Status.LOCKED) {
      throw new IllegalArgumentException("Account is locked. Try again later.");
    }
    if (user.getStatus() == User.Status.INACTIVE) {
      throw new IllegalArgumentException("Account is inactive");
    }
  }

  private LoginResponse toLoginResponse(User user) {
    String token = jwtUtil.generateToken(user.getEmail(), user.getRole());
    return new LoginResponse(token, user.getUserId(), user.getUsername(), user.getRole().name());
  }

  public void forgotPassword(ForgotPasswordRequest request) {
    String email = request.getEmail();

    // 1. Check the cooldown BEFORE querying the database to prevent revealing whether an email exists
    //    via response latency, while also avoiding spamming the database or mail service.
    if (rateLimitService.isInCooldown(email)) {
      long remaining = rateLimitService.getRemainingCooldownSeconds(email);
      throw new PasswordResetCooldownException(remaining);
    }

    User user =
            userRepository
                    .findByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Email không tồn tại trong hệ thống"));

    String rawPassword = generateRandomPassword();
    user.setPasswordHash(passwordEncoder.encode(rawPassword));
    userRepository.save(user);

    emailService.sendNewPasswordEmail(user.getEmail(), rawPassword);

    // 2. Only mark the cooldown AFTER the email has been successfully sent.
    rateLimitService.markRequestSent(email);
  }

  // ==================== PROFILE ====================

  public User getCurrentUser(String email) {
    return userRepository
        .findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người dùng"));
  }

  @Transactional
  public User updateUsername(String email, UpdateProfileRequest request) {
    User user = getCurrentUser(email);

    String newUsername = request.getUsername().trim();

    if (!user.getUsername().equals(newUsername) && userRepository.existsByUsername(newUsername)) {
      throw new IllegalArgumentException("Tên người dùng đã tồn tại");
    }

    user.setUsername(newUsername);
    return userRepository.save(user);
  }

  @Transactional
  public void changePassword(String email, ChangePasswordRequest request) {
    User user = getCurrentUser(email);

    if (!request.getNewPassword().equals(request.getConfirmPassword())) {
      throw new IllegalArgumentException("Mật khẩu xác nhận không khớp");
    }

    boolean hasExistingPassword = user.getPasswordHash() != null;

    if (hasExistingPassword) {
      if (request.getCurrentPassword() == null
          || !passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
        throw new IllegalArgumentException("Mật khẩu hiện tại không đúng");
      }
      if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
        throw new IllegalArgumentException("Mật khẩu mới không được trùng mật khẩu cũ");
      }
    }
    // User Google have ever been password -> user create first password, don't need currentPassword

    user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
    userRepository.save(user);
  }
}
