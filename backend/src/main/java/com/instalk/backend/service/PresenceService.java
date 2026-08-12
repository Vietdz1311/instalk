package com.instalk.backend.service;

import com.instalk.backend.dto.OnlineStatusPayload;
import com.instalk.backend.entity.User;
import com.instalk.backend.repository.UserRepository;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PresenceService {

  private final SimpMessagingTemplate messagingTemplate;
  private final UserRepository userRepository;

  // Track online users by email → userId
  private final ConcurrentHashMap<String, Long> onlineSessions = new ConcurrentHashMap<>();

  public void userConnected(String email, String sessionId) {
    userRepository
        .findByEmail(email)
        .ifPresent(
            user -> {
              boolean wasOffline = !onlineSessions.containsValue(user.getUserId());
              onlineSessions.put(sessionId, user.getUserId());
              if (wasOffline) {
                broadcastPresence(user, true);
              }
            });
  }

  public void userDisconnected(String sessionId) {
    Long userId = onlineSessions.remove(sessionId);
    if (userId != null && !onlineSessions.containsValue(userId)) {
      userRepository.findById(userId).ifPresent(user -> broadcastPresence(user, false));
    }
  }

  public boolean isOnline(Long userId) {
    return onlineSessions.containsValue(userId);
  }

  public Set<Long> getOnlineUserIds() {
    return new HashSet<>(onlineSessions.values());
  }

  private void broadcastPresence(User user, boolean online) {
    OnlineStatusPayload payload =
        OnlineStatusPayload.builder()
            .userId(user.getUserId())
            .username(user.getUsername())
            .online(online)
            .build();
    messagingTemplate.convertAndSend("/topic/presence", payload);
  }
}
