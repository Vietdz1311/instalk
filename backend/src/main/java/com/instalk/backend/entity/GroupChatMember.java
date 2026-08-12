package com.instalk.backend.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

@Entity
@Table(name = "group_chat_members")
@Data
public class GroupChatMember {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "member_id")
  private Long memberId;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "group_id", nullable = false)
  private GroupChat groupChat;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;

  @Enumerated(EnumType.STRING)
  @Column(name = "member_role")
  private MemberRole memberRole = MemberRole.MEMBER;

  @Column(name = "joined_at")
  private LocalDateTime joinedAt = LocalDateTime.now();

  public enum MemberRole {
    MEMBER,
    GROUP_ADMIN
  }
}
