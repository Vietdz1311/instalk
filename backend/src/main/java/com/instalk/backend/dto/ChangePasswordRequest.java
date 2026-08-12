package com.instalk.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordRequest {

  /** This may be null if the user logged in via Google and has never set a password. */
  private String currentPassword;

  @NotBlank(message = "Vui lòng nhập mật khẩu mới")
  @Size(min = 6, message = "Mật khẩu mới phải có ít nhất 6 ký tự")
  private String newPassword;

  @NotBlank(message = "Vui lòng xác nhận mật khẩu mới")
  private String confirmPassword;
}
