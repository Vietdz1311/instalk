package com.instalk.backend.repository;

import com.instalk.backend.entity.NotificationRecipient;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRecipientRepository
    extends JpaRepository<NotificationRecipient, Long> {

  @Query(
      """
            SELECT nr FROM NotificationRecipient nr
            JOIN FETCH nr.notification n
            LEFT JOIN FETCH n.createdBy
            WHERE nr.user.userId = :userId
              AND n.status = 'ACTIVE'
            ORDER BY n.createdAt DESC
            """)
  List<NotificationRecipient> findAllActiveByUserId(@Param("userId") Long userId);

  Optional<NotificationRecipient> findByNotificationNotificationIdAndUserUserId(
      Long notificationId, Long userId);

  @Modifying
  @Query(
      """
            UPDATE NotificationRecipient nr
            SET nr.isRead = true, nr.readAt = :readAt
            WHERE nr.user.userId = :userId
              AND nr.isRead = false
              AND nr.notification.notificationId IN (
                  SELECT n.notificationId FROM Notification n WHERE n.status = 'ACTIVE'
              )
            """)
  int markAllAsReadForUser(@Param("userId") Long userId, @Param("readAt") LocalDateTime readAt);

  boolean existsByNotificationNotificationIdAndUserUserId(Long notificationId, Long userId);
}
