package com.instalk.backend.service;

import com.instalk.backend.dto.*;
import com.instalk.backend.dto.ChatRoomResponse.ChatMemberResponse;
import com.instalk.backend.entity.*;
import com.instalk.backend.entity.GroupChatMember.MemberRole;
import com.instalk.backend.entity.Message.ChatType;
import com.instalk.backend.repository.GroupChatMemberRepository;
import com.instalk.backend.repository.GroupChatRepository;
import com.instalk.backend.repository.MessageRepository;
import com.instalk.backend.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ChatService {

  private final MessageRepository messageRepository;
  private final GroupChatRepository groupChatRepository;
  private final GroupChatMemberRepository memberRepository;
  private final UserRepository userRepository;
  private final SimpMessagingTemplate messagingTemplate;
  private final PresenceService presenceService;
  private final AiMessageService aiMessageService;

  // ─── Helpers ─────────────────────────────────────────────────────────────

  private User requireUser(String email) {
    return userRepository
        .findByEmail(email)
        .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
  }

  private User requireUserById(Long id) {
    return userRepository
        .findById(id)
        .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
  }

  public MessageResponse toMessageResponse(Message msg, Long roomId) {
    List<AttachmentResponse> attachmentDtos =
            Boolean.TRUE.equals(msg.getIsDeleted())
                    ? List.of()
                    : msg.getAttachments().stream()
                    .map(
                            a ->
                                    AttachmentResponse.builder()
                                            .attachmentId(a.getAttachmentId())
                                            .fileUrl(a.getFileUrl())
                                            .fileType(String.valueOf(a.getFileType()))
                                            .fileSize(a.getFileSize())
                                            .uploadedAt(a.getUploadedAt().toString())
                                            .build())
                    .collect(Collectors.toList());

    return MessageResponse.builder()
            .messageId(msg.getMessageId())
            .roomId(roomId)
            .chatType(msg.getChatType())
            .senderId(msg.getSender().getUserId())
            .senderUsername(msg.getSender().getUsername())
            .senderAvatarUrl(msg.getSender().getAvatarUrl())
            .content(Boolean.TRUE.equals(msg.getIsDeleted()) ? null : msg.getContent())
            .status(msg.getStatus())
            .isAiTriggered(Boolean.TRUE.equals(msg.getIsAiTriggered()))
            .isDeleted(Boolean.TRUE.equals(msg.getIsDeleted()))
            .editedAt(msg.getEditedAt() != null ? msg.getEditedAt().toString() : null)
            .sentAt(msg.getSentAt().toString())
            .attachments(attachmentDtos)
            .build();
  }

  private ChatMemberResponse toMemberResponse(
      User user, MemberRole role, Long memberId, LocalDateTime joinedAt) {
    return ChatMemberResponse.builder()
        .memberId(memberId)
        .userId(user.getUserId())
        .username(user.getUsername())
        .avatarUrl(user.getAvatarUrl())
        .memberRole(role.name())
        .isOnline(presenceService.isOnline(user.getUserId()))
        .joinedAt(joinedAt != null ? joinedAt.toString() : null)
        .build();
  }

  // ─── Get Rooms for user ───────────────────────────────────────────────────

  @Transactional(readOnly = true)
  public List<ChatRoomResponse> getRoomsForUser(String email) {
    User me = requireUser(email);
    List<ChatRoomResponse> result = new ArrayList<>();

    // 1) Group rooms
    List<GroupChat> groups = groupChatRepository.findGroupsByMember(me.getUserId());
    for (GroupChat g : groups) {
      List<ChatMemberResponse> members =
          g.getMembers().stream()
              .map(
                  m ->
                      toMemberResponse(
                          m.getUser(), m.getMemberRole(), m.getMemberId(), m.getJoinedAt()))
              .collect(Collectors.toList());

      Optional<Message> lastMsg =
          messageRepository.findLastGroupMessage(g.getGroupId(), PageRequest.of(0, 1)).stream()
              .findFirst();

      result.add(
          ChatRoomResponse.builder()
              .roomId(g.getGroupId())
              .roomType("GROUP")
              .roomName(g.getGroupName())
              .createdBy(g.getCreatedBy().getUserId())
              .ownerId(
                  g.getOwner() != null ? g.getOwner().getUserId() : g.getCreatedBy().getUserId())
              .createdAt(g.getCreatedAt().toString())
              .members(members)
              .lastMessage(lastMsg.map(m -> toMessageResponse(m, g.getGroupId())).orElse(null))
              .unreadCount(0)
              .build());
    }

    Set<Long> onlineIds = presenceService.getOnlineUserIds();
    List<User> allUsers =
        userRepository.findAllActiveByRoles(List.of(User.Role.USER, User.Role.ADMIN));

    for (User other : allUsers) {
      if (other.getUserId().equals(me.getUserId())) continue;

      List<Message> directMsgs =
          messageRepository.findDirectMessages(me.getUserId(), other.getUserId());
      if (directMsgs.isEmpty()) continue;

      Message lastMsg = directMsgs.get(directMsgs.size() - 1);

      long rid = buildDirectRoomId(me.getUserId(), other.getUserId());

      List<ChatMemberResponse> members =
          List.of(
              ChatMemberResponse.builder()
                  .memberId(me.getUserId())
                  .userId(me.getUserId())
                  .username(me.getUsername())
                  .avatarUrl(me.getAvatarUrl())
                  .memberRole("MEMBER")
                  .isOnline(true)
                  .build(),
              ChatMemberResponse.builder()
                  .memberId(other.getUserId())
                  .userId(other.getUserId())
                  .username(other.getUsername())
                  .avatarUrl(other.getAvatarUrl())
                  .memberRole("MEMBER")
                  .isOnline(onlineIds.contains(other.getUserId()))
                  .build());

      result.add(
          ChatRoomResponse.builder()
              .roomId(rid)
              .roomType("PRIVATE")
              .roomName(null)
              .createdBy(me.getUserId())
              .ownerId(me.getUserId())
              .members(members)
              .lastMessage(toMessageResponse(lastMsg, rid))
              .unreadCount(0)
              .build());
    }

    return result;
  }

  /** Deterministic synthetic ID for a DIRECT conversation. */
  public static long buildDirectRoomId(long a, long b) {
    long lo = Math.min(a, b);
    long hi = Math.max(a, b);
    return lo * 1_000_000L + hi;
  }

  // ─── Get Messages ─────────────────────────────────────────────────────────

  @Transactional(readOnly = true)
  public List<MessageResponse> getMessages(Long roomId, String email) {
    User me = requireUser(email);

    // Determine if it's a group room or direct
    if (!groupChatRepository.existsById(roomId)) {
      long[] pair = decodeDirectRoomId(roomId);
      if (pair[0] != me.getUserId() && pair[1] != me.getUserId()) {
        throw new IllegalArgumentException("Access denied");
      }
      long otherUserId = pair[0] == me.getUserId() ? pair[1] : pair[0];
      return messageRepository.findDirectMessages(me.getUserId(), otherUserId).stream()
          .map(m -> toMessageResponse(m, roomId))
          .collect(Collectors.toList());
    }

    // Group
    if (!memberRepository.existsByGroupChat_GroupIdAndUser_UserId(roomId, me.getUserId())) {
      throw new IllegalArgumentException("Access denied");
    }
    return messageRepository.findGroupMessages(roomId).stream()
        .map(m -> toMessageResponse(m, roomId))
        .collect(Collectors.toList());
  }

  private long[] decodeDirectRoomId(long roomId) {
    long lo = roomId / 1_000_000L;
    long hi = roomId % 1_000_000L;
    return new long[] {lo, hi};
  }

  // ─── Send Message (called from WebSocket or REST) ─────────────────────────

  public MessageResponse sendMessage(String senderEmail, SendMessageRequest req) {
    User sender = requireUser(senderEmail);

    boolean hasContent = req.getContent() != null && !req.getContent().isBlank();
    boolean hasAttachments = req.getAttachments() != null && !req.getAttachments().isEmpty();
    if (!hasContent && !hasAttachments) {
      throw new IllegalArgumentException("Message must have content or at least one attachment");
    }

    Message msg = new Message();
    msg.setSender(sender);
    msg.setContent(hasContent ? req.getContent() : null);
    msg.setIsAiTriggered(false);
    msg.setIsDeleted(false);
    msg.setSentAt(LocalDateTime.now());

    long roomId;

    if (ChatType.GROUP.name().equals(req.getChatType())) {
      GroupChat group =
          groupChatRepository
              .findById(req.getGroupId())
              .orElseThrow(() -> new IllegalArgumentException("Group not found"));
      if (!memberRepository.existsByGroupChat_GroupIdAndUser_UserId(
          group.getGroupId(), sender.getUserId())) {
        throw new IllegalArgumentException("You are not a member of this group");
      }
      msg.setChatType(ChatType.GROUP);
      msg.setGroupChat(group);
      roomId = group.getGroupId();
    } else if (ChatType.DIRECT.name().equals(req.getChatType())) {
      if (req.getReceiverId() == null) {
        throw new IllegalArgumentException("receiverId is required for a direct message");
      }
      User receiver = requireUserById(req.getReceiverId());
      if (receiver.getUserId().equals(sender.getUserId())) {
        throw new IllegalArgumentException("Cannot send a direct message to yourself");
      }
      msg.setChatType(ChatType.DIRECT);
      msg.setReceiver(receiver);
      roomId = buildDirectRoomId(sender.getUserId(), receiver.getUserId());
    } else {
      throw new IllegalArgumentException("Unsupported chat type");
    }

    if (hasAttachments) {
      for (AttachmentRequest ar : req.getAttachments()) {
        MessageAttachment att = new MessageAttachment();
        att.setMessage(msg);
        att.setFileUrl(ar.getFileUrl());
        att.setFileType(
            ar.getFileType() != null
                ? MessageAttachment.FileType.valueOf(ar.getFileType())
                : MessageAttachment.FileType.IMAGE);
        att.setFileSize(ar.getFileSize());
        msg.getAttachments().add(att);
      }
    }

    msg = messageRepository.save(msg);
    MessageResponse response = toMessageResponse(msg, roomId);

    // Broadcast via WebSocket
    if (ChatType.GROUP.name().equals(req.getChatType())) {
      messagingTemplate.convertAndSend("/topic/group/" + req.getGroupId(), response);
    } else {
      messagingTemplate.convertAndSendToUser(
              msg.getReceiver().getEmail(), "/queue/messages", response);
      messagingTemplate.convertAndSendToUser(senderEmail, "/queue/messages", response);
    }

// ─── @AI trigger ───
    if (hasContent && aiMessageService.isAiTrigger(req.getContent())) {
      String question = aiMessageService.extractQuestion(req.getContent());
      if (ChatType.GROUP.name().equals(req.getChatType())) {
        aiMessageService.replyToGroup(req.getGroupId(), question);
      } else {
        aiMessageService.replyToDirect(senderEmail, req.getReceiverId(), question);
      }
    }

    return response;
  }

  // ─── Edit Message ─────────────────────────────────────────────────────────

  public MessageResponse editMessage(String callerEmail, Long messageId, String newContent) {
    User caller = requireUser(callerEmail);
    Message msg =
        messageRepository
            .findById(messageId)
            .orElseThrow(() -> new IllegalArgumentException("Message not found"));

    if (!msg.getSender().getUserId().equals(caller.getUserId())) {
      throw new IllegalArgumentException("You can only edit your own messages");
    }
    if (Boolean.TRUE.equals(msg.getIsDeleted())) {
      throw new IllegalArgumentException("Cannot edit a deleted message");
    }
    if (newContent == null || newContent.isBlank()) {
      throw new IllegalArgumentException("Content cannot be empty");
    }

    msg.setContent(newContent);
    msg.setEditedAt(LocalDateTime.now());
    msg = messageRepository.save(msg);

    long roomId = resolveRoomId(msg);
    MessageResponse response = toMessageResponse(msg, roomId);

    // Broadcast edit event via WebSocket
    broadcastMessageEvent(msg, response, "MESSAGE_EDITED");

    return response;
  }

  // ─── Delete Message (soft-delete) ─────────────────────────────────────────

  public MessageResponse deleteMessage(String callerEmail, Long messageId) {
    User caller = requireUser(callerEmail);
    Message msg =
        messageRepository
            .findById(messageId)
            .orElseThrow(() -> new IllegalArgumentException("Message not found"));

    if (!msg.getSender().getUserId().equals(caller.getUserId())) {
      throw new IllegalArgumentException("You can only delete your own messages");
    }
    if (Boolean.TRUE.equals(msg.getIsDeleted())) {
      throw new IllegalArgumentException("Message is already deleted");
    }

    msg.setIsDeleted(true);
    msg.setDeletedBy(caller);
    msg.setDeletedAt(LocalDateTime.now());
    msg = messageRepository.save(msg);

    long roomId = resolveRoomId(msg);
    MessageResponse response = toMessageResponse(msg, roomId);

    // Broadcast delete event via WebSocket
    broadcastMessageEvent(msg, response, "MESSAGE_DELETED");

    return response;
  }

  /** Resolve the roomId (groupId or synthetic direct roomId) from a Message. */
  private long resolveRoomId(Message msg) {
    if (msg.getChatType() == ChatType.GROUP) {
      return msg.getGroupChat().getGroupId();
    }
    return buildDirectRoomId(msg.getSender().getUserId(), msg.getReceiver().getUserId());
  }

  /** Broadcast a message event (edit / delete) to the correct WebSocket destination. */
  private void broadcastMessageEvent(Message msg, MessageResponse response, String eventType) {
    // Wrap in an event envelope so the client can distinguish event types
    Map<String, Object> envelope = Map.of("type", eventType, "payload", response);
    if (msg.getChatType() == ChatType.GROUP) {
      messagingTemplate.convertAndSend(
          "/topic/group/" + msg.getGroupChat().getGroupId() + "/event", (Object) envelope);
    } else {
      messagingTemplate.convertAndSendToUser(
          msg.getReceiver().getEmail(), "/queue/messages", envelope);
      messagingTemplate.convertAndSendToUser(
          msg.getSender().getEmail(), "/queue/messages", envelope);
    }
  }

  public ChatRoomResponse createGroup(String ownerEmail, CreateGroupRequest req) {
    User owner = requireUser(ownerEmail);

    GroupChat group = new GroupChat();
    group.setGroupName(req.getGroupName());
    group.setCreatedBy(owner);
    group.setOwner(owner);
    group = groupChatRepository.save(group);

    // Add owner as GROUP_ADMIN
    GroupChatMember ownerMember = new GroupChatMember();
    ownerMember.setGroupChat(group);
    ownerMember.setUser(owner);
    ownerMember.setMemberRole(MemberRole.GROUP_ADMIN);
    ownerMember.setJoinedAt(LocalDateTime.now());
    memberRepository.save(ownerMember);

    // Add other members
    if (req.getMemberIds() != null) {
      for (Long uid : req.getMemberIds()) {
        if (uid.equals(owner.getUserId())) continue;
        User u = requireUserById(uid);
        GroupChatMember m = new GroupChatMember();
        m.setGroupChat(group);
        m.setUser(u);
        m.setMemberRole(MemberRole.MEMBER);
        m.setJoinedAt(LocalDateTime.now());
        memberRepository.save(m);
      }
    }

    GroupChat finalGroup = groupChatRepository.findById(group.getGroupId()).orElseThrow();
    return buildGroupRoomResponse(finalGroup);
  }

  public ChatRoomResponse addMember(String callerEmail, Long groupId, Long newUserId) {
    User caller = requireUser(callerEmail);
    GroupChat group =
        groupChatRepository
            .findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found"));

    GroupChatMember callerMember =
        memberRepository
            .findByGroupChat_GroupIdAndUser_UserId(groupId, caller.getUserId())
            .orElseThrow(() -> new IllegalArgumentException("You are not in this group"));

    if (!group.getOwner().getUserId().equals(caller.getUserId())) {
      throw new IllegalArgumentException("Only the group owner can add members");
    }

    if (memberRepository.existsByGroupChat_GroupIdAndUser_UserId(groupId, newUserId)) {
      throw new IllegalArgumentException("User is already in this group");
    }

    User newUser = requireUserById(newUserId);
    GroupChatMember newMember = new GroupChatMember();
    newMember.setGroupChat(group);
    newMember.setUser(newUser);
    newMember.setMemberRole(MemberRole.MEMBER);
    newMember.setJoinedAt(LocalDateTime.now());
    memberRepository.save(newMember);

    // Notify group
    messagingTemplate.convertAndSend(
        "/topic/group/" + groupId + "/event",
        (Object)
            Map.of("type", "MEMBER_ADDED", "userId", newUserId, "username", newUser.getUsername()));
    messagingTemplate.convertAndSendToUser(
        newUser.getEmail(), "/queue/group-events", Map.of("type", "ROOMS_CHANGED"));

    return buildGroupRoomResponse(groupChatRepository.findById(groupId).orElseThrow());
  }

  public void removeMember(String callerEmail, Long groupId, Long targetUserId) {
    User caller = requireUser(callerEmail);

    GroupChatMember callerMember =
        memberRepository
            .findByGroupChat_GroupIdAndUser_UserId(groupId, caller.getUserId())
            .orElseThrow(() -> new IllegalArgumentException("You are not in this group"));

    GroupChat group = callerMember.getGroupChat();
    if (!group.getOwner().getUserId().equals(caller.getUserId())) {
      throw new IllegalArgumentException("Only the group owner can remove members");
    }

    if (caller.getUserId().equals(targetUserId)) {
      throw new IllegalArgumentException("Cannot remove yourself; use leaveGroup instead");
    }

    memberRepository.deleteByGroupChat_GroupIdAndUser_UserId(groupId, targetUserId);

    User removed = requireUserById(targetUserId);
    messagingTemplate.convertAndSend(
        "/topic/group/" + groupId + "/event",
        (Object)
            Map.of(
                "type",
                "MEMBER_REMOVED",
                "userId",
                targetUserId,
                "username",
                removed.getUsername()));
    messagingTemplate.convertAndSendToUser(
        removed.getEmail(), "/queue/group-events", Map.of("type", "ROOMS_CHANGED"));
  }

  public void leaveGroup(String callerEmail, Long groupId) {
    User caller = requireUser(callerEmail);
    GroupChat group =
        groupChatRepository
            .findById(groupId)
            .orElseThrow(() -> new IllegalArgumentException("Group not found"));

    GroupChatMember callerMember =
        memberRepository
            .findByGroupChat_GroupIdAndUser_UserId(groupId, caller.getUserId())
            .orElseThrow(() -> new IllegalArgumentException("You are not in this group"));

    boolean isOwner =
        group.getOwner() != null && group.getOwner().getUserId().equals(caller.getUserId());

    // Remove the caller first
    memberRepository.deleteByGroupChat_GroupIdAndUser_UserId(groupId, caller.getUserId());

    // If caller was the owner, transfer ownership
    if (isOwner) {
      List<GroupChatMember> remaining =
          memberRepository.findByGroupChat_GroupIdOrderByJoinedAtAsc(groupId);
      if (!remaining.isEmpty()) {
        GroupChatMember newOwnerMember = remaining.get(0);
        newOwnerMember.setMemberRole(MemberRole.GROUP_ADMIN);
        memberRepository.save(newOwnerMember);
        group.setOwner(newOwnerMember.getUser());
        groupChatRepository.save(group);

        messagingTemplate.convertAndSend(
            "/topic/group/" + groupId + "/event",
            (Object)
                Map.of(
                    "type", "OWNER_CHANGED",
                    "newOwnerId", newOwnerMember.getUser().getUserId(),
                    "newOwnerUsername", newOwnerMember.getUser().getUsername()));
      } else {
        // No members left, delete the group
        groupChatRepository.deleteById(groupId);
        return;
      }
    }

    messagingTemplate.convertAndSend(
        "/topic/group/" + groupId + "/event",
        (Object)
            Map.of(
                "type",
                "MEMBER_LEFT",
                "userId",
                caller.getUserId(),
                "username",
                caller.getUsername()));
  }

  // ─── Users list for Contacts ──────────────────────────────────────────────

  @Transactional(readOnly = true)
  public List<Map<String, Object>> getAllUsers(String callerEmail) {
    User me = requireUser(callerEmail);
    Set<Long> onlineIds = presenceService.getOnlineUserIds();
    return userRepository.findAllActiveByRoles(List.of(User.Role.USER, User.Role.ADMIN)).stream()
        .filter(u -> !u.getUserId().equals(me.getUserId()))
        .map(
            u -> {
              // Map.of() throws NullPointerException if any value is null — use HashMap instead
              Map<String, Object> m = new java.util.HashMap<>();
              m.put("userId", u.getUserId());
              m.put("username", u.getUsername());
              m.put("email", u.getEmail());
              m.put("avatarUrl", u.getAvatarUrl() != null ? u.getAvatarUrl() : "");
              m.put("isOnline", onlineIds.contains(u.getUserId()));
              return m;
            })
        .collect(Collectors.toList());
  }

  // ─── Private helpers ──────────────────────────────────────────────────────

  private ChatRoomResponse buildGroupRoomResponse(GroupChat g) {
    List<ChatMemberResponse> members =
        g.getMembers().stream()
            .map(
                m ->
                    toMemberResponse(
                        m.getUser(), m.getMemberRole(), m.getMemberId(), m.getJoinedAt()))
            .collect(Collectors.toList());

    Optional<Message> lastMsg =
        messageRepository.findLastGroupMessage(g.getGroupId(), PageRequest.of(0, 1)).stream()
            .findFirst();

    return ChatRoomResponse.builder()
        .roomId(g.getGroupId())
        .roomType("GROUP")
        .roomName(g.getGroupName())
        .createdBy(g.getCreatedBy().getUserId())
        .ownerId(g.getOwner() != null ? g.getOwner().getUserId() : g.getCreatedBy().getUserId())
        .createdAt(g.getCreatedAt().toString())
        .members(members)
        .lastMessage(lastMsg.map(m -> toMessageResponse(m, g.getGroupId())).orElse(null))
        .unreadCount(0)
        .build();
  }
}
