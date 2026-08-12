package com.instalk.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Entity
@Table(name = "notifications")
@Data
public class Notification {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "notification_id")
  private Long notificationId;

  @Column(nullable = false, length = 150)
  private String title;

  @Column(columnDefinition = "TEXT", nullable = false)
  private String content;

  @Enumerated(EnumType.STRING)
  private NotificationType type;

  @Enumerated(EnumType.STRING)
  @Column(name = "target_group")
  private TargetGroup targetGroup = TargetGroup.ALL;

  @Enumerated(EnumType.STRING)
  private NotificationStatus status = NotificationStatus.DRAFT;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "created_by")
  private User createdBy;

  @Column(name = "created_at")
  private LocalDateTime createdAt = LocalDateTime.now();

  @OneToMany(mappedBy = "notification", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<NotificationRecipient> recipients = new ArrayList<>();

  public enum NotificationType {
    SYSTEM,
    PERSONAL
  }

  public enum TargetGroup {
    ALL,
    USER,
    ADMIN,
    AI
  }

  public enum NotificationStatus {
    ACTIVE,
    DRAFT,
    ARCHIVED
  }
}
