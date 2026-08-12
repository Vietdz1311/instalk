package com.instalk.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

@Entity
@Table(name = "messages")
@Data
public class Message {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "message_id")
  private Long messageId;

  @Enumerated(EnumType.STRING)
  @Column(name = "chat_type", nullable = false)
  private ChatType chatType;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "sender_id", nullable = false)
  private User sender;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "receiver_id")
  private User receiver;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "group_id")
  private GroupChat groupChat;

  @Column(columnDefinition = "TEXT")
  private String content;

  @Enumerated(EnumType.STRING)
  private MessageStatus status = MessageStatus.SENT;

  @Column(name = "is_ai_triggered")
  private Boolean isAiTriggered = false;

  @Column(name = "related_user_id")
  private Long relatedUserId;

  @Column(name = "is_deleted")
  private Boolean isDeleted = false;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "deleted_by")
  private User deletedBy;

  @Column(name = "deleted_at")
  private LocalDateTime deletedAt;

  @Column(name = "edited_at")
  private LocalDateTime editedAt;

  @Column(name = "sent_at")
  private LocalDateTime sentAt = LocalDateTime.now();

  @OneToMany(mappedBy = "message", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<MessageAttachment> attachments = new ArrayList<>();

  public enum ChatType {
    DIRECT,
    GROUP
  }

  public enum MessageStatus {
    SENT,
    DELIVERED,
    READ
  }
}
