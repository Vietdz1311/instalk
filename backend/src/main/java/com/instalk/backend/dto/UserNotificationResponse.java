package com.instalk.backend.dto;

import com.instalk.backend.entity.NotificationRecipient;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserNotificationResponse {
  private Long notificationId;
  private String title;
  private String content;
  private String type;
  private Boolean isRead;
  private LocalDateTime createdAt;

  public static UserNotificationResponse from(NotificationRecipient recipient) {
    if (recipient == null) return null;
    var notification = recipient.getNotification();
    return UserNotificationResponse.builder()
        .notificationId(notification.getNotificationId())
        .title(notification.getTitle())
        .content(notification.getContent())
        .type(notification.getType() != null ? notification.getType().name() : null)
        .isRead(recipient.getIsRead())
        .createdAt(notification.getCreatedAt())
        .build();
  }
}
