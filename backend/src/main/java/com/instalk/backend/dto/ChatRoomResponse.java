package com.instalk.backend.dto;

import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoomResponse {

  private Long roomId;
  private String roomType; // "PRIVATE" | "GROUP"
  private String roomName;
  private Long createdBy;
  private Long ownerId;
  private String createdAt;
  private List<ChatMemberResponse> members;
  private MessageResponse lastMessage;
  private int unreadCount;

  @Data
  @Builder
  @NoArgsConstructor
  @AllArgsConstructor
  public static class ChatMemberResponse {
    private Long memberId;
    private Long userId;
    private String username;
    private String avatarUrl;
    private String memberRole; // "MEMBER" | "GROUP_ADMIN"
    private boolean isOnline;
    private String joinedAt;
  }
}
