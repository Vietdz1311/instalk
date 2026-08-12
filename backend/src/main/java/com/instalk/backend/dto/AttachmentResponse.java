package com.instalk.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AttachmentResponse {
  private Long attachmentId;
  private String fileUrl;
  private String fileType;
  private Long fileSize;
  private String uploadedAt;
}
