package com.instalk.backend.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateUserRequest {

  @NotBlank(message = "Username không được để trống")
  @Size(min = 3, max = 50, message = "Username phải từ 3 đến 50 ký tự")
  private String username;

  // Role can be changed (USER / ADMIN)
  private String role;
}
