package com.instalk.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "user_id")
  private Long userId;

  @Column(nullable = false, unique = true, length = 50)
  private String username;

  @Column(nullable = false, unique = true, length = 100)
  private String email;

  /** Null when the account was created via Google Sign-In only. */
  @Column(name = "password_hash")
  private String passwordHash;

  @Column(name = "google_id", unique = true, length = 128)
  private String googleId;

  @Column(name = "avatar_url", length = 255)
  private String avatarUrl;

  @Enumerated(EnumType.STRING)
  private Role role = Role.USER;

  @Enumerated(EnumType.STRING)
  private Status status = Status.ACTIVE;

  @Column(name = "created_at")
  private LocalDateTime createdAt = LocalDateTime.now();

  public enum Role {
    USER,
    ADMIN,
    AI
  }

  public enum Status {
    ACTIVE,
    LOCKED,
    INACTIVE
  }
}
