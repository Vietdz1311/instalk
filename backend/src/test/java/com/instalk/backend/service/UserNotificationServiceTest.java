package com.instalk.backend.service;

import static org.junit.jupiter.api.Assertions.*;

import com.instalk.backend.dto.UserNotificationResponse;
import com.instalk.backend.dto.admin.CreateNotificationRequest;
import com.instalk.backend.entity.User;
import com.instalk.backend.repository.NotificationRecipientRepository;
import com.instalk.backend.repository.NotificationRepository;
import com.instalk.backend.repository.UserRepository;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class UserNotificationServiceTest {

  @Autowired private UserNotificationService userNotificationService;

  @Autowired private AdminNotificationService adminNotificationService;

  @Autowired private NotificationRepository notificationRepository;

  @Autowired private NotificationRecipientRepository notificationRecipientRepository;

  @Autowired private UserRepository userRepository;

  private User admin;
  private User user;

  @BeforeEach
  void setUp() {
    notificationRepository.deleteAll();

    // Create test admin
    admin =
        userRepository
            .findByEmail("admin_notif_test@instalk.com")
            .orElseGet(
                () -> {
                  User u = new User();
                  u.setUsername("admin_notif_test");
                  u.setEmail("admin_notif_test@instalk.com");
                  u.setRole(User.Role.ADMIN);
                  u.setStatus(User.Status.ACTIVE);
                  return userRepository.save(u);
                });

    // Create test user
    user =
        userRepository
            .findByEmail("user_notif_test@instalk.com")
            .orElseGet(
                () -> {
                  User u = new User();
                  u.setUsername("user_notif_test");
                  u.setEmail("user_notif_test@instalk.com");
                  u.setRole(User.Role.USER);
                  u.setStatus(User.Status.ACTIVE);
                  return userRepository.save(u);
                });
  }

  @Test
  void testActiveNotificationDistributionAndRead() {
    // 1. Create an ACTIVE notification with target ALL
    CreateNotificationRequest req = new CreateNotificationRequest();
    req.setTitle("Global System Warning");
    req.setContent("This goes out to everyone.");
    req.setType("SYSTEM");
    req.setTargetGroup("ALL");
    req.setStatus("ACTIVE");

    adminNotificationService.createNotification(req, admin.getEmail());

    // 2. Retrieve user notifications
    List<UserNotificationResponse> notifs =
        userNotificationService.getUserNotifications(user.getEmail());
    assertFalse(notifs.isEmpty());

    UserNotificationResponse targetNotif =
        notifs.stream()
            .filter(n -> n.getTitle().equals("Global System Warning"))
            .findFirst()
            .orElse(null);

    assertNotNull(targetNotif);
    assertFalse(targetNotif.getIsRead());

    // 3. Mark it as read
    UserNotificationResponse readResp =
        userNotificationService.markAsRead(targetNotif.getNotificationId(), user.getEmail());
    assertTrue(readResp.getIsRead());

    // 4. Verify mark all as read
    userNotificationService.markAllAsRead(user.getEmail());
    List<UserNotificationResponse> recheck =
        userNotificationService.getUserNotifications(user.getEmail());
    assertTrue(recheck.stream().allMatch(UserNotificationResponse::getIsRead));
  }
}
