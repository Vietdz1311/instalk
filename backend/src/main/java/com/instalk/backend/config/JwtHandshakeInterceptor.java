package com.instalk.backend.config;

import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component
public class JwtHandshakeInterceptor implements ChannelInterceptor {

  private final JwtUtil jwtUtil;

  public JwtHandshakeInterceptor(JwtUtil jwtUtil) {
    this.jwtUtil = jwtUtil;
  }

  @Override
  public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
    StompHeaderAccessor accessor =
        MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

    if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
      String authHeader = accessor.getFirstNativeHeader("Authorization");

      if (authHeader != null && authHeader.startsWith("Bearer ")) {
        String token = authHeader.substring(7);

        if (jwtUtil.isTokenValid(token)) {
          String email = jwtUtil.extractEmail(token);

          System.out.println(
              ">>> WebSocket connected with email: [" + email + "]"); // ← THÊM DÒNG NÀY
          Authentication auth =
              new UsernamePasswordAuthenticationToken(email, null, java.util.List.of());
          accessor.setUser(auth);
        } else {
          throw new org.springframework.messaging.MessagingException(
              "Token không hợp lệ hoặc đã hết hạn");
        }
      } else {
        throw new org.springframework.messaging.MessagingException(
            "Thiếu thông tin xác thực (Authorization header)");
      }
    }
    return message;
  }
}
