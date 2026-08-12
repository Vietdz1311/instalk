package com.instalk.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class AttachmentRequest {

  @NotBlank private String fileUrl;

  private String fileType = "IMAGE";

  private Long fileSize;
}
