package com.instalk.backend.repository;

import com.instalk.backend.entity.Message;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MessageRepository extends JpaRepository<Message, Long> {

  // Direct messages between two users
  @Query(
          """
            SELECT m FROM Message m
            WHERE m.chatType = 'DIRECT'
              AND m.isDeleted = false
              AND (
                (m.sender.userId = :userA AND m.receiver.userId = :userB)
                OR (m.sender.userId = :userB AND m.receiver.userId = :userA)
                OR (m.sender.role = 'AI'
                    AND ((m.receiver.userId = :userA AND m.relatedUserId = :userB)
                      OR (m.receiver.userId = :userB AND m.relatedUserId = :userA)))
              )
            ORDER BY m.sentAt ASC
            """)
  List<Message> findDirectMessages(@Param("userA") Long userA, @Param("userB") Long userB);

  // Group messages
  @Query(
      """
        SELECT m FROM Message m
        WHERE m.chatType = 'GROUP'
          AND m.groupChat.groupId = :groupId
          AND m.isDeleted = false
        ORDER BY m.sentAt ASC
        """)
  List<Message> findGroupMessages(@Param("groupId") Long groupId);

  // Last direct message between two users
  @Query(
          """
            SELECT m FROM Message m
            WHERE m.chatType = 'DIRECT'
              AND m.isDeleted = false
              AND (
                (m.sender.userId = :userA AND m.receiver.userId = :userB)
                OR (m.sender.userId = :userB AND m.receiver.userId = :userA)
                OR (m.sender.role = 'AI'
                    AND ((m.receiver.userId = :userA AND m.relatedUserId = :userB)
                      OR (m.receiver.userId = :userB AND m.relatedUserId = :userA)))
              )
            ORDER BY m.sentAt DESC
            """)
  Page<Message> findLastDirectMessage(
          @Param("userA") Long userA, @Param("userB") Long userB, Pageable pageable);;

  // Last group message
  @Query(
          """
            SELECT m FROM Message m
            WHERE m.chatType = 'GROUP'
              AND m.groupChat.groupId = :groupId
              AND m.isDeleted = false
            ORDER BY m.sentAt DESC
            """)
  Page<Message> findLastGroupMessage(@Param("groupId") Long groupId, Pageable pageable);

  // ── Dashboard queries ─────────────────────────────────────

  /** total message by real time */
  @Query("SELECT COUNT(m) FROM Message m WHERE m.sentAt >= :from AND m.isDeleted = false")
  long countMessagesSince(@Param("from") LocalDateTime from);

  /** total AI message by real time */
  @Query(
      "SELECT COUNT(m) FROM Message m WHERE m.sentAt >= :from AND m.isAiTriggered = true AND m.isDeleted = false")
  long countAiMessagesSince(@Param("from") LocalDateTime from);

  /** total AI message all time */
  @Query("SELECT COUNT(m) FROM Message m WHERE m.isAiTriggered = true AND m.isDeleted = false")
  long countAllAiMessages();

  /** total message all time*/
//  @Query("SELECT COUNT(m) FROM Message m WHERE m.isDeleted = false")
  long countByIsDeletedFalse();

//  long countByIsDeletedFalse(boolean isDeleted);

  /** total message by day — return Object[]{date::date, count} */
  @Query(
      value =
          """
        SELECT CAST(m.sent_at AS DATE) AS day, COUNT(*) AS cnt
        FROM messages m
        WHERE m.sent_at >= :from AND m.is_deleted = false
        GROUP BY CAST(m.sent_at AS DATE)
        ORDER BY day ASC
        """,
      nativeQuery = true)
  List<Object[]> countMessagesGroupByDay(@Param("from") LocalDateTime from);
}
