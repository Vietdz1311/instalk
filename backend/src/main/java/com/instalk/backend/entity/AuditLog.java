package com.instalk.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "audit_logs")
@Data
public class AuditLog {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "log_id")
  private Long logId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private User user;

  @Column(name = "action_type", nullable = false, length = 50)
  private String actionType;

  @Column(length = 255)
  private String description;

  @Column(name = "ip_address", length = 45)
  private String ipAddress;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "related_message_id")
  private Message relatedMessage;

  @Column(name = "prompt_content", columnDefinition = "TEXT")
  private String promptContent;

  @Column(name = "response_content", columnDefinition = "TEXT")
  private String responseContent;

  @Column(name = "created_at")
  private LocalDateTime createdAt = LocalDateTime.now();
}
