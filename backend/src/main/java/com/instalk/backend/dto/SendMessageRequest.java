package com.instalk.backend.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.Data;

@Data
public class SendMessageRequest {

  private String content; // null/blank if have attachments

  @NotNull private String chatType; // "DIRECT" | "GROUP"

  private Long receiverId;
  private Long groupId;

  private List<AttachmentRequest> attachments;
}
