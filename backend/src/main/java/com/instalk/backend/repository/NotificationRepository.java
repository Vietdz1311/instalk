package com.instalk.backend.repository;

import com.instalk.backend.entity.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

  @Query(
      "SELECT n FROM Notification n "
          + "LEFT JOIN FETCH n.createdBy "
          + "WHERE (:keyword IS NULL OR :keyword = '' OR "
          + "       LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR "
          + "       LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) "
          + "AND (:type IS NULL OR n.type = :type) "
          + "AND (:status IS NULL OR n.status = :status)")
  Page<Notification> searchNotifications(
      @Param("keyword") String keyword,
      @Param("type") Notification.NotificationType type,
      @Param("status") Notification.NotificationStatus status,
      Pageable pageable);
}
