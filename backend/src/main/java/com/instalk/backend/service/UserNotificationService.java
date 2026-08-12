package com.instalk.backend.service;

import com.instalk.backend.dto.UserNotificationResponse;
import com.instalk.backend.entity.NotificationRecipient;
import com.instalk.backend.entity.User;
import com.instalk.backend.exception.ResourceNotFoundException;
import com.instalk.backend.repository.NotificationRecipientRepository;
import com.instalk.backend.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserNotificationService {

  private final NotificationRecipientRepository notificationRecipientRepository;
  private final UserRepository userRepository;

  // ── Get all active notifications for the current user ─────
  public List<UserNotificationResponse> getUserNotifications(String userEmail) {
    User user =
        userRepository
            .findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

    return notificationRecipientRepository.findAllActiveByUserId(user.getUserId()).stream()
        .map(UserNotificationResponse::from)
        .toList();
  }

  // ── Mark a specific notification as read ──────────────────
  @Transactional
  public UserNotificationResponse markAsRead(Long notificationId, String userEmail) {
    User user =
        userRepository
            .findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

    NotificationRecipient recipient =
        notificationRecipientRepository
            .findByNotificationNotificationIdAndUserUserId(notificationId, user.getUserId())
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "Không tìm thấy thông báo hoặc thông báo không gửi tới bạn"));

    recipient.setIsRead(true);
    recipient.setReadAt(LocalDateTime.now());
    NotificationRecipient saved = notificationRecipientRepository.save(recipient);

    return UserNotificationResponse.from(saved);
  }

  // ── Mark all active notifications as read ──────────────────
  @Transactional
  public void markAllAsRead(String userEmail) {
    User user =
        userRepository
            .findByEmail(userEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));

    notificationRecipientRepository.markAllAsReadForUser(user.getUserId(), LocalDateTime.now());
  }
}
