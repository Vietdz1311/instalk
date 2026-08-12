package com.instalk.backend.service;

import com.instalk.backend.dto.admin.*;
import com.instalk.backend.entity.User;
import com.instalk.backend.exception.ResourceNotFoundException;
import com.instalk.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminUserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

    // ── UC-07: User list (pagination + search)─────────
  public PageResponse<UserResponse> getUsers(
      String keyword, String statusStr, String roleStr, int page, int size) {

    User.Status status = parseStatus(statusStr);
    User.Role role = parseRole(roleStr);

    var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    Page<User> result = userRepository.searchUsers(keyword, status, role, pageable);

    var content = result.getContent().stream().map(UserResponse::from).toList();

    return new PageResponse<>(
        content,
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages(),
        result.isLast());
  }

  // ── UC-08: Create account (Admin) ──────────────────────────
  @Transactional
  public UserResponse createUser(AdminCreateUserRequest req) {
    // BR-01: email must unique
    if (userRepository.existsByEmail(req.getEmail())) {
      throw new IllegalArgumentException("MSG07: Email này đã được đăng ký trong hệ thống");
    }
    if (userRepository.existsByUsername(req.getUsername())) {
      throw new IllegalArgumentException("Username đã tồn tại");
    }

    User user = new User();
    user.setUsername(req.getUsername());
    user.setEmail(req.getEmail());
    user.setPasswordHash(passwordEncoder.encode(req.getPassword())); // BR-10
    user.setRole(parseRole(req.getRole()) != null ? parseRole(req.getRole()) : User.Role.USER);
    user.setStatus(User.Status.ACTIVE);

    return UserResponse.from(userRepository.save(user));
  }

  // ── UC-09 / Edit information (excluding password). ─────
  @Transactional
  public UserResponse updateUser(Long userId, UpdateUserRequest req) {
    User user = findById(userId);

    // Editing of AI account information is not permitted.
    if (user.getRole() == User.Role.AI) {
      throw new IllegalArgumentException("Không thể chỉnh sửa tài khoản AI");
    }

    user.setUsername(req.getUsername());

    if (req.getRole() != null) {
      User.Role newRole = parseRole(req.getRole());
      if (newRole != null && newRole != User.Role.AI) {
        user.setRole(newRole);
      }
    }

    return UserResponse.from(userRepository.save(user));
  }

  // ── UC-09: Lock user ───────────────────────────────────────
  @Transactional
  public UserResponse lockUser(Long userId) {
    User user = findById(userId);

    if (user.getRole() == User.Role.ADMIN) {
      throw new IllegalArgumentException("Không thể khóa tài khoản Admin");
    }
    if (user.getStatus() == User.Status.LOCKED) {
      throw new IllegalArgumentException("Tài khoản đã bị khóa");
    }

    user.setStatus(User.Status.LOCKED);
    return UserResponse.from(userRepository.save(user));
  }

  // ── UC-09: Unlock user ─────────────────────────────────────
  @Transactional
  public UserResponse unlockUser(Long userId) {
    User user = findById(userId);

    if (user.getStatus() != User.Status.LOCKED) {
      throw new IllegalArgumentException("Tài khoản không ở trạng thái bị khóa");
    }

    user.setStatus(User.Status.ACTIVE);
    return UserResponse.from(userRepository.save(user));
  }

  // ── Get single user ────────────────────────────────────────
  public UserResponse getUser(Long userId) {
    return UserResponse.from(findById(userId));
  }

  // ── Helpers ────────────────────────────────────────────────
  private User findById(Long userId) {
    return userRepository
        .findById(userId)
        .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy user với ID: " + userId));
  }

  private User.Status parseStatus(String s) {
    if (s == null || s.isBlank()) return null;
    try {
      return User.Status.valueOf(s.toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  private User.Role parseRole(String r) {
    if (r == null || r.isBlank()) return null;
    try {
      return User.Role.valueOf(r.toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }
}
