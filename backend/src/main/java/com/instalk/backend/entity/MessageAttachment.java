package com.instalk.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "message_attachments")
@Data
public class MessageAttachment {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "attachment_id")
  private Long attachmentId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "message_id", nullable = false)
  private Message message;

  @Column(name = "file_url", nullable = false, length = 255)
  private String fileUrl;

  @Enumerated(EnumType.STRING)
  @Column(name = "file_type")
  private FileType fileType = FileType.IMAGE;

  @Column(name = "file_size")
  private Long fileSize;

  @Column(name = "uploaded_at")
  private LocalDateTime uploadedAt = LocalDateTime.now();

  public enum FileType {
    IMAGE,
    FILE
  }
}
