package com.instalk.backend.repository;

import com.instalk.backend.entity.GroupChat;
import com.instalk.backend.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GroupChatRepository extends JpaRepository<GroupChat, Long> {

  // All groups where user is a member
  @Query(
      """
        SELECT g FROM GroupChat g
        JOIN g.members m
        WHERE m.user.userId = :userId
        ORDER BY g.createdAt DESC
        """)
  List<GroupChat> findGroupsByMember(@Param("userId") Long userId);

  // Check if user is member of group
  @Query(
      """
        SELECT COUNT(m) > 0 FROM GroupChatMember m
        WHERE m.groupChat.groupId = :groupId
          AND m.user.userId = :userId
        """)
  boolean isMember(@Param("groupId") Long groupId, @Param("userId") Long userId);

  Optional<GroupChat> findByGroupIdAndOwner(Long groupId, User owner);
}
