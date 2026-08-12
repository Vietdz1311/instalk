package com.instalk.backend.dto;

import com.instalk.backend.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserProfileResponse {
  private Long userId;
  private String username;
  private String email;
  private String avatarUrl;
  private String role;
  private String status;
  private boolean hasPassword;

  public static UserProfileResponse from(User u) {
    return new UserProfileResponse(
        u.getUserId(),
        u.getUsername(),
        u.getEmail(),
        u.getAvatarUrl(),
        u.getRole().name(),
        u.getStatus().name(),
        u.getPasswordHash() != null);
  }
}
