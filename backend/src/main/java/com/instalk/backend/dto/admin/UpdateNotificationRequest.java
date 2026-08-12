package com.instalk.backend.dto.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateNotificationRequest {
  @NotBlank(message = "Tiêu đề không được để trống")
  @Size(max = 150, message = "Tiêu đề tối đa 150 ký tự")
  private String title;

  @NotBlank(message = "Nội dung không được để trống")
  private String content;

  @NotBlank(message = "Loại thông báo không được để trống")
  private String type; // SYSTEM or PERSONAL

  @NotBlank(message = "Đối tượng nhận không được để trống")
  private String targetGroup; // ALL or USER or ADMIN or AI

  @NotBlank(message = "Trạng thái không được để trống")
  private String status; // ACTIVE or DRAFT or ARCHIVED
}
