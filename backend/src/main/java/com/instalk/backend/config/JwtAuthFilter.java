package com.instalk.backend.config;

import com.instalk.backend.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

  private final JwtUtil jwtUtil;
  private final UserRepository userRepository;

  @Override
  protected void doFilterInternal(
      HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
      throws ServletException, IOException {

    String token = extractToken(request);

    if (token != null && jwtUtil.isTokenValid(token)) {
      String email = jwtUtil.extractEmail(token);
      String role = jwtUtil.extractRole(token);

      userRepository
          .findByEmail(email)
          .ifPresent(
              user -> {
                if (user.getStatus() != com.instalk.backend.entity.User.Status.LOCKED) {
                  var auth =
                      new UsernamePasswordAuthenticationToken(
                          email, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
                  SecurityContextHolder.getContext().setAuthentication(auth);
                }
              });
    }

    filterChain.doFilter(request, response);
  }

  private String extractToken(HttpServletRequest request) {
    String header = request.getHeader("Authorization");
    if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
      return header.substring(7);
    }
    return null;
  }
}
