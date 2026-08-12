package com.instalk.backend.config;

import com.instalk.backend.service.PresenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@RequiredArgsConstructor
public class WebSocketEventListener {

  private final PresenceService presenceService;

  @EventListener
  public void handleWebSocketConnectListener(SessionConnectedEvent event) {
    StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
    String email = getEmail(accessor);
    if (email != null) {
      presenceService.userConnected(email, accessor.getSessionId());
    }
  }

  @EventListener
  public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
    StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
    String sessionId = accessor.getSessionId();
    if (sessionId != null) {
      presenceService.userDisconnected(sessionId);
    }
  }

  private String getEmail(StompHeaderAccessor accessor) {
    if (accessor.getUser() != null) {
      return accessor.getUser().getName();
    }
    return null;
  }
}
