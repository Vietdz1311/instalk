package com.instalk.backend.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.instalk.backend.entity.Message.ChatType;
import com.instalk.backend.entity.Message.MessageStatus; // hoặc Status tùy theo enum định nghĩa trong Message entity
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MessageResponse {

  private Long messageId;
  private Long roomId;

  private ChatType chatType;

  private Long senderId;
  private String senderUsername;
  private String senderAvatarUrl;
  private String content;

  private MessageStatus status;

  @JsonProperty("isAiTriggered")
  private boolean isAiTriggered;

  @JsonProperty("isDeleted")
  private boolean isDeleted;

  private String editedAt;
  private String sentAt;

  @Builder.Default
  private List<AttachmentResponse> attachments = new ArrayList<>();
}