package com.instalk.backend.dto.admin;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminCreateUserRequest {

  @NotBlank(message = "Username không được để trống")
  @Size(min = 3, max = 50, message = "Username phải từ 3 đến 50 ký tự")
  private String username;

  @NotBlank(message = "Email không được để trống")
  @Email(message = "Email không hợp lệ")
  private String email;

  // BR-02: At least 8 characters, including letters and numbers.
  @NotBlank(message = "Mật khẩu không được để trống")
  @Size(min = 8, message = "Mật khẩu tối thiểu 8 ký tự")
  @Pattern(
      regexp = "^(?=.*[A-Za-z])(?=.*\\d).+$",
      message = "Mật khẩu phải chứa ít nhất 1 chữ cái và 1 số")
  private String password;

  // Defaults to USER if not provided.
  private String role = "USER";
}
