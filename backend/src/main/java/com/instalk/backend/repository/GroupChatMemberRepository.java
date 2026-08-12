package com.instalk.backend.repository;

import com.instalk.backend.entity.GroupChatMember;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface GroupChatMemberRepository extends JpaRepository<GroupChatMember, Long> {

  Optional<GroupChatMember> findByGroupChat_GroupIdAndUser_UserId(Long groupId, Long userId);

  List<GroupChatMember> findByGroupChat_GroupIdOrderByJoinedAtAsc(Long groupId);

  @Query(
      """
        SELECT m FROM GroupChatMember m
        WHERE m.groupChat.groupId = :groupId
          AND m.memberRole = 'GROUP_ADMIN'
        """)
  List<GroupChatMember> findAdmins(@Param("groupId") Long groupId);

  boolean existsByGroupChat_GroupIdAndUser_UserId(Long groupId, Long userId);

  void deleteByGroupChat_GroupIdAndUser_UserId(Long groupId, Long userId);

  List<GroupChatMember> findByUser_UserId(Long userId);
}
