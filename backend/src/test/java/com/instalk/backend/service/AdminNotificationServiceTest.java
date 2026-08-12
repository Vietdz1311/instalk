package com.instalk.backend.service;

import static org.junit.jupiter.api.Assertions.*;

import com.instalk.backend.dto.admin.CreateNotificationRequest;
import com.instalk.backend.dto.admin.PageResponse;
import com.instalk.backend.dto.admin.SystemNotificationResponse;
import com.instalk.backend.dto.admin.UpdateNotificationRequest;
import com.instalk.backend.entity.User;
import com.instalk.backend.repository.NotificationRepository;
import com.instalk.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class AdminNotificationServiceTest {

  @Autowired private AdminNotificationService adminNotificationService;

  @Autowired private NotificationRepository notificationRepository;

  @Autowired private UserRepository userRepository;

  private User admin;

  @BeforeEach
  void setUp() {
    notificationRepository.deleteAll();

    // Check if admin user exists, else create one
    admin =
        userRepository
            .findByEmail("admin_test@instalk.com")
            .orElseGet(
                () -> {
                  User u = new User();
                  u.setUsername("admin_test");
                  u.setEmail("admin_test@instalk.com");
                  u.setRole(User.Role.ADMIN);
                  return userRepository.save(u);
                });
  }

  @Test
  void testCreateAndGetNotification() {
    CreateNotificationRequest req = new CreateNotificationRequest();
    req.setTitle("Test Title");
    req.setContent("Test Content");
    req.setType("SYSTEM");
    req.setTargetGroup("ALL");
    req.setStatus("DRAFT");

    SystemNotificationResponse resp =
        adminNotificationService.createNotification(req, admin.getEmail());

    assertNotNull(resp.getId());
    assertEquals("Test Title", resp.getTitle());
    assertEquals("SYSTEM", resp.getType());
    assertEquals("DRAFT", resp.getStatus());

    PageResponse<SystemNotificationResponse> list =
        adminNotificationService.getNotifications("Test", "", "", 0, 10);
    assertEquals(1, list.getContent().size());
    assertEquals("Test Title", list.getContent().get(0).getTitle());
  }

  @Test
  void testUpdateAndArchiveNotification() {
    CreateNotificationRequest req = new CreateNotificationRequest();
    req.setTitle("Original Title");
    req.setContent("Original Content");
    req.setType("SYSTEM");
    req.setTargetGroup("ALL");
    req.setStatus("DRAFT");

    SystemNotificationResponse created =
        adminNotificationService.createNotification(req, admin.getEmail());

    UpdateNotificationRequest updateReq = new UpdateNotificationRequest();
    updateReq.setTitle("Updated Title");
    updateReq.setContent("Updated Content");
    updateReq.setType("PERSONAL");
    updateReq.setTargetGroup("USER");
    updateReq.setStatus("ACTIVE");

    SystemNotificationResponse updated =
        adminNotificationService.updateNotification(created.getId(), updateReq);
    assertEquals("Updated Title", updated.getTitle());
    assertEquals("PERSONAL", updated.getType());
    assertEquals("ACTIVE", updated.getStatus());

    SystemNotificationResponse archived =
        adminNotificationService.archiveNotification(created.getId());
    assertEquals("ARCHIVED", archived.getStatus());
  }
}
