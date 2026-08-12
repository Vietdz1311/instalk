package com.instalk.backend.repository;

import com.instalk.backend.entity.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface UserRepository extends JpaRepository<User, Long> {

  @Query(
      """
            SELECT u FROM User u
            WHERE u.status = 'ACTIVE'
              AND u.role IN :roles
            """)
  List<User> findAllActiveByRoles(@Param("roles") List<User.Role> roles);

  Optional<User> findByEmail(String email);

  Optional<User> findByGoogleId(String googleId);

  Optional<User> findFirstByRole(User.Role role);

  boolean existsByEmail(String email);

  boolean existsByUsername(String username);

  // Search by username or email (case-insensitive), and filter by status.
  @Query(
      """
            SELECT u FROM User u
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email)    LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:status IS NULL OR :status = '' OR u.status = :status)
              AND (:role   IS NULL OR :role   = '' OR u.role   = :role)
            """)
  Page<User> searchUsers(
      @Param("keyword") String keyword,
      @Param("status") User.Status status,
      @Param("role") User.Role role,
      Pageable pageable);

  // ── Dashboard queries ──────────────────────────────────────

  /** Count user by status */
  long countByStatus(User.Status status);

  /** count user by role */
  long countByRole(User.Role role);

  /** User regis by day — return Object[]{date, count} */
  @Query(
      value =
          """
        SELECT CAST(u.created_at AS DATE) AS day, COUNT(*) AS cnt
        FROM users u
        WHERE u.created_at >= :from
        GROUP BY CAST(u.created_at AS DATE)
        ORDER BY day ASC
        """,
      nativeQuery = true)
  List<Object[]> countUsersCreatedGroupByDay(@Param("from") LocalDateTime from);
}
