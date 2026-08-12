package com.instalk.backend.dto.admin;

import com.instalk.backend.entity.User;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class UserResponse {

  private Long userId;
  private String username;
  private String email;
  private String role;
  private String status;
  private boolean isOnline;
  private LocalDateTime createdAt;

  // Factory method — converting from entity to DTO
  // Never expose passwordHash externally
  public static UserResponse from(User user) {
    UserResponse dto = new UserResponse();
    dto.setUserId(user.getUserId());
    dto.setUsername(user.getUsername());
    dto.setEmail(user.getEmail());
    dto.setRole(user.getRole().name());
    dto.setStatus(user.getStatus().name());
    dto.setOnline(false);
    dto.setCreatedAt(user.getCreatedAt());
    return dto;
  }
}
