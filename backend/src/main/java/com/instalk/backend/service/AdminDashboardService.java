package com.instalk.backend.service;

import com.instalk.backend.dto.admin.DashboardStatsResponse;
import com.instalk.backend.dto.admin.DashboardStatsResponse.DailyCount;
import com.instalk.backend.entity.User;
import com.instalk.backend.repository.MessageRepository;
import com.instalk.backend.repository.UserRepository;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

  private final UserRepository userRepository;
  private final MessageRepository messageRepository;
  private final PresenceService presenceService;

  private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

  @Transactional(readOnly = true)
  public DashboardStatsResponse getStats() {

    // ── User stats ──────────────────────────────────────────
    long totalUsers = userRepository.count();
    long activeUsers = userRepository.countByStatus(User.Status.ACTIVE);
    long lockedUsers = userRepository.countByStatus(User.Status.LOCKED);
    long inactiveUsers = userRepository.countByStatus(User.Status.INACTIVE);
    long onlineUsers = presenceService.getOnlineUserIds().size();

    // ── Message stats ────────────────────────────────────────
    LocalDateTime now = LocalDateTime.now();
    long totalMessages = messageRepository.countByIsDeletedFalse();
    long totalAiMessages = messageRepository.countAllAiMessages();
    long messagesLast24h = messageRepository.countMessagesSince(now.minusHours(24));
    long messagesLast7Days = messageRepository.countMessagesSince(now.minusDays(7));
    long messagesLast30Days = messageRepository.countMessagesSince(now.minusDays(30));

    // ── Chart: message volume (30 day) ─────────────────────
    List<DailyCount> messageVolume =
        buildDailyCounts(messageRepository.countMessagesGroupByDay(now.minusDays(30)));

    // ── Chart: user growth (30 day) ─────────────────────────
    List<DailyCount> userGrowth =
        buildDailyCounts(userRepository.countUsersCreatedGroupByDay(now.minusDays(30)));

    return DashboardStatsResponse.builder()
        .totalUsers(totalUsers)
        .activeUsers(activeUsers)
        .lockedUsers(lockedUsers)
        .inactiveUsers(inactiveUsers)
        .onlineUsers(onlineUsers)
        .totalMessages(totalMessages)
        .totalAiMessages(totalAiMessages)
        .messagesLast24h(messagesLast24h)
        .messagesLast7Days(messagesLast7Days)
        .messagesLast30Days(messagesLast30Days)
        .messageVolume(messageVolume)
        .userGrowth(userGrowth)
        .build();
  }

  /** Move Object[]{date, count} → List<DailyCount> */
  private List<DailyCount> buildDailyCounts(List<Object[]> rows) {
    List<DailyCount> result = new ArrayList<>();
    for (Object[] row : rows) {
      String date = String.valueOf(row[0]); // java.sql.Date → string
      long count = ((Number) row[1]).longValue();
      result.add(DailyCount.builder().date(date).count(count).build());
    }
    return result;
  }
}
