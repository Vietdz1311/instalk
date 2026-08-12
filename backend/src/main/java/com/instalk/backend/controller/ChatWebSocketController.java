package com.instalk.backend.controller;

import com.instalk.backend.dto.SendMessageRequest;
import com.instalk.backend.service.ChatService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

  private final ChatService chatService;

  /**
   * Client sends to /app/chat.send Server persists, then broadcasts to: -
   * /user/{receiverEmail}/queue/messages (DIRECT) - /topic/group/{groupId} (GROUP)
   */
  @MessageMapping("/chat.send")
  public void sendMessage(SendMessageRequest request, Principal principal) {
    chatService.sendMessage(principal.getName(), request);
  }
}
