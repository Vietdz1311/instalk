package com.instalk.backend.controller;

import com.instalk.backend.dto.ChatRoomResponse;
import com.instalk.backend.dto.CreateGroupRequest;
import com.instalk.backend.dto.MessageResponse;
import com.instalk.backend.service.ChatService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

  private final ChatService chatService;

  /** Get all rooms (DIRECT + GROUP) for the authenticated user. */
  @GetMapping("/rooms")
  public ResponseEntity<List<ChatRoomResponse>> getRooms(Principal principal) {
    return ResponseEntity.ok(chatService.getRoomsForUser(principal.getName()));
  }

  /** Get message history for a room. */
  @GetMapping("/rooms/{roomId}/messages")
  public ResponseEntity<List<MessageResponse>> getMessages(
      @PathVariable Long roomId, Principal principal) {
    return ResponseEntity.ok(chatService.getMessages(roomId, principal.getName()));
  }

  /** Create a new group chat. */
  @PostMapping("/groups")
  public ResponseEntity<ChatRoomResponse> createGroup(
      @Valid @RequestBody CreateGroupRequest req, Principal principal) {
    return ResponseEntity.ok(chatService.createGroup(principal.getName(), req));
  }

  /** Add a member to an existing group (GROUP_ADMIN only). */
  @PostMapping("/groups/{groupId}/members")
  public ResponseEntity<ChatRoomResponse> addMember(
      @PathVariable Long groupId, @RequestBody Map<String, Long> body, Principal principal) {
    Long userId = body.get("userId");
    if (userId == null) {
      return ResponseEntity.badRequest().build();
    }
    return ResponseEntity.ok(chatService.addMember(principal.getName(), groupId, userId));
  }

  /** Remove a member from a group (GROUP_ADMIN only). */
  @DeleteMapping("/groups/{groupId}/members/{userId}")
  public ResponseEntity<Void> removeMember(
      @PathVariable Long groupId, @PathVariable Long userId, Principal principal) {
    chatService.removeMember(principal.getName(), groupId, userId);
    return ResponseEntity.noContent().build();
  }

  /** Leave a group (any member; ownership transfers if the owner leaves). */
  @PostMapping("/groups/{groupId}/leave")
  public ResponseEntity<Void> leaveGroup(@PathVariable Long groupId, Principal principal) {
    chatService.leaveGroup(principal.getName(), groupId);
    return ResponseEntity.noContent().build();
  }

  /** Get all users (for Contacts view and member selection). */
  @GetMapping("/users")
  public ResponseEntity<List<Map<String, Object>>> getAllUsers(Principal principal) {
    return ResponseEntity.ok(chatService.getAllUsers(principal.getName()));
  }

  /** Edit a message (only sender can edit, cannot edit deleted messages). */
  @PatchMapping("/messages/{messageId}")
  public ResponseEntity<MessageResponse> editMessage(
      @PathVariable Long messageId, @RequestBody Map<String, String> body, Principal principal) {
    String content = body.get("content");
    if (content == null || content.isBlank()) {
      return ResponseEntity.badRequest().build();
    }
    return ResponseEntity.ok(chatService.editMessage(principal.getName(), messageId, content));
  }

  /** Soft-delete a message (only sender can delete; content hidden but record kept in DB). */
  @DeleteMapping("/messages/{messageId}")
  public ResponseEntity<MessageResponse> deleteMessage(
      @PathVariable Long messageId, Principal principal) {
    return ResponseEntity.ok(chatService.deleteMessage(principal.getName(), messageId));
  }
}
