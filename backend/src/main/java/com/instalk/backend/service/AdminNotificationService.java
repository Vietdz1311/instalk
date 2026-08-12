package com.instalk.backend.service;

import com.instalk.backend.dto.UserNotificationResponse;
import com.instalk.backend.dto.admin.CreateNotificationRequest;
import com.instalk.backend.dto.admin.PageResponse;
import com.instalk.backend.dto.admin.SystemNotificationResponse;
import com.instalk.backend.dto.admin.UpdateNotificationRequest;
import com.instalk.backend.entity.Notification;
import com.instalk.backend.entity.NotificationRecipient;
import com.instalk.backend.entity.User;
import com.instalk.backend.exception.ResourceNotFoundException;
import com.instalk.backend.repository.NotificationRecipientRepository;
import com.instalk.backend.repository.NotificationRepository;
import com.instalk.backend.repository.UserRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminNotificationService {

  private final NotificationRepository notificationRepository;
  private final NotificationRecipientRepository notificationRecipientRepository;
  private final UserRepository userRepository;
  private final SimpMessagingTemplate messagingTemplate;

  // ── Get list of notifications (paginated + search) ─────────
  public PageResponse<SystemNotificationResponse> getNotifications(
      String keyword, String typeStr, String statusStr, int page, int size) {

    Notification.NotificationType type = parseType(typeStr);
    Notification.NotificationStatus status = parseStatus(statusStr);

    var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
    Page<Notification> result =
        notificationRepository.searchNotifications(keyword, type, status, pageable);

    var content = result.getContent().stream().map(SystemNotificationResponse::from).toList();

    return new PageResponse<>(
        content,
        result.getNumber(),
        result.getSize(),
        result.getTotalElements(),
        result.getTotalPages(),
        result.isLast());
  }

  // ── Create system notification ──────────────────────────
  @Transactional
  public SystemNotificationResponse createNotification(
      CreateNotificationRequest req, String adminEmail) {
    User admin =
        userRepository
            .findByEmail(adminEmail)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin Admin"));

    Notification notification = new Notification();
    notification.setTitle(req.getTitle().trim());
    notification.setContent(req.getContent().trim());
    notification.setType(parseRequiredType(req.getType()));
    notification.setTargetGroup(parseRequiredTargetGroup(req.getTargetGroup()));
    notification.setStatus(parseRequiredStatus(req.getStatus()));
    notification.setCreatedBy(admin);

    Notification saved = notificationRepository.save(notification);

    // If active, generate recipient records
    if (saved.getStatus() == Notification.NotificationStatus.ACTIVE) {
      createRecipientsForActiveNotification(saved);
    }

    return SystemNotificationResponse.from(saved);
  }

  // ── Update notification ──────────────────────────────────
  @Transactional
  public SystemNotificationResponse updateNotification(Long id, UpdateNotificationRequest req) {
    Notification notification =
        notificationRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo"));

    if (notification.getStatus() == Notification.NotificationStatus.ARCHIVED) {
      throw new IllegalArgumentException("Không thể chỉnh sửa thông báo đã lưu trữ");
    }

    Notification.NotificationStatus oldStatus = notification.getStatus();
    Notification.NotificationStatus newStatus = parseRequiredStatus(req.getStatus());

    notification.setTitle(req.getTitle().trim());
    notification.setContent(req.getContent().trim());
    notification.setType(parseRequiredType(req.getType()));
    notification.setTargetGroup(parseRequiredTargetGroup(req.getTargetGroup()));
    notification.setStatus(newStatus);

    Notification saved = notificationRepository.save(notification);

    // If status changed to ACTIVE, generate recipients
    if (newStatus == Notification.NotificationStatus.ACTIVE
        && oldStatus != Notification.NotificationStatus.ACTIVE) {
      createRecipientsForActiveNotification(saved);
    }

    return SystemNotificationResponse.from(saved);
  }

  // ── Archive (hide) notification ───────────────────────────
  @Transactional
  public SystemNotificationResponse archiveNotification(Long id) {
    Notification notification =
        notificationRepository
            .findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo"));

    notification.setStatus(Notification.NotificationStatus.ARCHIVED);
    return SystemNotificationResponse.from(notificationRepository.save(notification));
  }

  // ── Recipient Generation Logic ─────────────────────────────
  private void createRecipientsForActiveNotification(Notification notification) {
    List<User.Role> roles;
    switch (notification.getTargetGroup()) {
      case ALL -> roles = List.of(User.Role.USER, User.Role.ADMIN);
      case USER -> roles = List.of(User.Role.USER);
      case ADMIN -> roles = List.of(User.Role.ADMIN);
      case AI -> roles = List.of(User.Role.AI);
      default -> roles = List.of();
    }

    List<User> targets = userRepository.findAllActiveByRoles(roles);
    for (User user : targets) {
      if (!notificationRecipientRepository.existsByNotificationNotificationIdAndUserUserId(
          notification.getNotificationId(), user.getUserId())) {
        NotificationRecipient recipient = new NotificationRecipient();
        recipient.setNotification(notification);
        recipient.setUser(user);
        recipient.setIsRead(false);
        NotificationRecipient savedRecipient = notificationRecipientRepository.save(recipient);

        System.out.println(">>> Sending WS notification to: " + user.getEmail());
        messagingTemplate.convertAndSendToUser(
            user.getEmail(), "/queue/notifications", UserNotificationResponse.from(savedRecipient));
      }
    }
  }

  // ── Helper Parsers ────────────────────────────────────────
  private Notification.NotificationType parseType(String typeStr) {
    if (typeStr == null || typeStr.isBlank()) return null;
    try {
      return Notification.NotificationType.valueOf(typeStr.toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  private Notification.NotificationStatus parseStatus(String statusStr) {
    if (statusStr == null || statusStr.isBlank()) return null;
    try {
      return Notification.NotificationStatus.valueOf(statusStr.toUpperCase());
    } catch (IllegalArgumentException e) {
      return null;
    }
  }

  private Notification.NotificationType parseRequiredType(String typeStr) {
    try {
      return Notification.NotificationType.valueOf(typeStr.toUpperCase());
    } catch (IllegalArgumentException | NullPointerException e) {
      throw new IllegalArgumentException("Loại thông báo không hợp lệ: " + typeStr);
    }
  }

  private Notification.TargetGroup parseRequiredTargetGroup(String tgStr) {
    try {
      return Notification.TargetGroup.valueOf(tgStr.toUpperCase());
    } catch (IllegalArgumentException | NullPointerException e) {
      throw new IllegalArgumentException("Đối tượng nhận không hợp lệ: " + tgStr);
    }
  }

  private Notification.NotificationStatus parseRequiredStatus(String statusStr) {
    try {
      return Notification.NotificationStatus.valueOf(statusStr.toUpperCase());
    } catch (IllegalArgumentException | NullPointerException e) {
      throw new IllegalArgumentException("Trạng thái không hợp lệ: " + statusStr);
    }
  }
}
