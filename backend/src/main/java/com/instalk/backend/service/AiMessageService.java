package com.instalk.backend.service;

import com.instalk.backend.dto.MessageResponse;
import com.instalk.backend.entity.GroupChat;
import com.instalk.backend.entity.Message;
import com.instalk.backend.entity.Message.ChatType;
import com.instalk.backend.entity.User;
import com.instalk.backend.repository.GroupChatRepository;
import com.instalk.backend.repository.MessageRepository;
import com.instalk.backend.repository.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AiMessageService {

    private static final String AI_PREFIX_REGEX = "(?i)^@AI\\s*";

    private final GeminiService geminiService;
    private final UserRepository userRepository;
    private final GroupChatRepository groupChatRepository;
    private final MessageRepository messageRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public boolean isAiTrigger(String content) {
        return content != null && content.trim().toUpperCase().startsWith("@AI");
    }

    public String extractQuestion(String content) {
        return content.trim().replaceFirst(AI_PREFIX_REGEX, "");
    }

    @Async
    @Transactional
    public void replyToDirect(String askerEmail, Long otherUserId, String question) {
        User aiUser = requireAiUser();
        User asker = userRepository.findByEmail(askerEmail)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + askerEmail));
        User other = userRepository.findById(otherUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + otherUserId));

        String answer = geminiService.askGemini(question);

        Message aiMsg = new Message();
        aiMsg.setSender(aiUser);
        aiMsg.setChatType(ChatType.DIRECT);
        aiMsg.setReceiver(asker);
        aiMsg.setRelatedUserId(other.getUserId());
        aiMsg.setContent(answer);
        aiMsg.setIsAiTriggered(true);
        aiMsg.setIsDeleted(false);
        aiMsg.setSentAt(LocalDateTime.now());
        aiMsg = messageRepository.save(aiMsg);

        long roomId = ChatService.buildDirectRoomId(asker.getUserId(), other.getUserId());
        MessageResponse response = toMessageResponse(aiMsg, roomId);

        messagingTemplate.convertAndSendToUser(asker.getEmail(), "/queue/messages", response);
        messagingTemplate.convertAndSendToUser(other.getEmail(), "/queue/messages", response);
    }

    @Async
    @Transactional
    public void replyToGroup(Long groupId, String question) {
        User aiUser = requireAiUser();
        GroupChat group = groupChatRepository.findById(groupId)
                .orElseThrow(() -> new IllegalArgumentException("Group not found"));

        String answer = geminiService.askGemini(question);

        Message aiMsg = new Message();
        aiMsg.setSender(aiUser);
        aiMsg.setChatType(ChatType.GROUP);
        aiMsg.setGroupChat(group);
        aiMsg.setContent(answer);
        aiMsg.setIsAiTriggered(true);
        aiMsg.setIsDeleted(false);
        aiMsg.setSentAt(LocalDateTime.now());
        aiMsg = messageRepository.save(aiMsg);

        MessageResponse response = toMessageResponse(aiMsg, groupId);
        messagingTemplate.convertAndSend("/topic/group/" + groupId, response);
    }

    private User requireAiUser() {
        return userRepository.findFirstByRole(User.Role.AI)
                .orElseThrow(() -> new IllegalStateException(
                        "Chưa có user role=AI trong DB, cần insert trước khi dùng tính năng này"));
    }

    private MessageResponse toMessageResponse(Message msg, Long roomId) {
        return MessageResponse.builder()
                .messageId(msg.getMessageId())
                .roomId(roomId)
                .chatType(msg.getChatType())
                .senderId(msg.getSender().getUserId())
                .senderUsername(msg.getSender().getUsername())
                .senderAvatarUrl(msg.getSender().getAvatarUrl())
                .content(msg.getContent())
                .status(msg.getStatus())
                .isAiTriggered(true)
                .isDeleted(false)
                .sentAt(msg.getSentAt().toString())
                .build();
    }
}