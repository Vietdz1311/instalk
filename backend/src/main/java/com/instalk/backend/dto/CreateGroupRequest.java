package com.instalk.backend.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.Data;

@Data
public class CreateGroupRequest {

  @NotBlank private String groupName;

  private List<Long> memberIds; // user IDs to include (excluding the creator)
}
