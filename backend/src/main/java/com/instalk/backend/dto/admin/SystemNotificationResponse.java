package com.instalk.backend.dto.admin;

import com.instalk.backend.entity.Notification;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemNotificationResponse {
  private Long id;
  private String title;
  private String content;
  private String type;
  private String targetGroup;
  private String status;
  private LocalDateTime createdAt;
  private String createdBy;

  public static SystemNotificationResponse from(Notification notification) {
    if (notification == null) return null;
    return SystemNotificationResponse.builder()
        .id(notification.getNotificationId())
        .title(notification.getTitle())
        .content(notification.getContent())
        .type(notification.getType() != null ? notification.getType().name() : null)
        .targetGroup(
            notification.getTargetGroup() != null ? notification.getTargetGroup().name() : null)
        .status(notification.getStatus() != null ? notification.getStatus().name() : null)
        .createdAt(notification.getCreatedAt())
        .createdBy(
            notification.getCreatedBy() != null
                ? notification.getCreatedBy().getUsername()
                : "Hệ thống")
        .build();
  }
}
