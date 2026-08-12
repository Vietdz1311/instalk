package com.instalk.backend.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/**
 * Verifies Google ID tokens or access tokens. Parallel to {@link JwtUtil} — infrastructure only, no
 * user business logic.
 */
@Component
public class GoogleTokenVerifier {

  private final String clientId;
  private final RestClient restClient;

  public GoogleTokenVerifier(@Value("${google.client-id:}") String clientId) {
    this.clientId = clientId;
    this.restClient = RestClient.create();
  }

  public GoogleProfile verify(String idToken) {
    return verifyIdToken(idToken);
  }

  /** Accepts either a Google ID token (JWT) or an OAuth access token. */
  public GoogleProfile verifyIdOrAccessToken(String token) {
    if (clientId == null || clientId.isBlank()) {
      throw new IllegalStateException("Google Sign-In is not configured (google.client-id)");
    }
    if (token == null || token.isBlank()) {
      throw new IllegalArgumentException("Google token is required");
    }
    // ID tokens are JWTs (3 base64 segments); access tokens are opaque.
    if (token.chars().filter(c -> c == '.').count() == 2) {
      return verifyIdToken(token);
    }
    return verifyAccessToken(token);
  }

  private GoogleProfile verifyIdToken(String idToken) {
    GoogleTokenInfo info;
    try {
      info =
          restClient
              .get()
              .uri("https://oauth2.googleapis.com/tokeninfo?id_token={token}", idToken)
              .retrieve()
              .body(GoogleTokenInfo.class);
    } catch (RestClientException e) {
      throw new IllegalArgumentException("Invalid or expired Google token");
    }

    if (info == null || info.getSub() == null) {
      throw new IllegalArgumentException("Invalid or expired Google token");
    }
    if (!clientId.equals(info.getAud())) {
      throw new IllegalArgumentException("Google token audience mismatch");
    }
    if (!info.isEmailVerified()) {
      throw new IllegalArgumentException("Google email is not verified");
    }
    if (info.getEmail() == null || info.getEmail().isBlank()) {
      throw new IllegalArgumentException("Google account has no email");
    }

    return new GoogleProfile(info.getSub(), info.getEmail(), info.getName(), info.getPicture());
  }

  private GoogleProfile verifyAccessToken(String accessToken) {
    GoogleUserInfo info;
    try {
      info =
          restClient
              .get()
              .uri("https://www.googleapis.com/oauth2/v3/userinfo")
              .header("Authorization", "Bearer " + accessToken)
              .retrieve()
              .body(GoogleUserInfo.class);
    } catch (RestClientException e) {
      throw new IllegalArgumentException("Invalid or expired Google access token");
    }

    if (info == null || info.getSub() == null) {
      throw new IllegalArgumentException("Invalid or expired Google access token");
    }
    if (!info.isEmailVerified()) {
      throw new IllegalArgumentException("Google email is not verified");
    }
    if (info.getEmail() == null || info.getEmail().isBlank()) {
      throw new IllegalArgumentException("Google account has no email");
    }

    return new GoogleProfile(info.getSub(), info.getEmail(), info.getName(), info.getPicture());
  }

  public record GoogleProfile(String googleId, String email, String name, String pictureUrl) {}

  @Getter
  @JsonIgnoreProperties(ignoreUnknown = true)
  private static class GoogleTokenInfo {
    private String sub;
    private String aud;
    private String email;

    @JsonProperty("email_verified")
    private Object emailVerified;

    private String name;
    private String picture;

    boolean isEmailVerified() {
      if (emailVerified instanceof Boolean b) {
        return b;
      }
      return emailVerified != null && "true".equalsIgnoreCase(emailVerified.toString());
    }
  }

  @Getter
  @JsonIgnoreProperties(ignoreUnknown = true)
  private static class GoogleUserInfo {
    private String sub;
    private String email;

    @JsonProperty("email_verified")
    private Object emailVerified;

    private String name;
    private String picture;

    boolean isEmailVerified() {
      if (emailVerified instanceof Boolean b) {
        return b;
      }
      // userinfo may omit email_verified when true for some accounts — require email presence
      if (emailVerified == null) {
        return email != null && !email.isBlank();
      }
      return "true".equalsIgnoreCase(emailVerified.toString());
    }
  }
}
