package com.instalk.backend.dto.admin;

import java.util.List;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DashboardStatsResponse {

  // ── User stats ─────────────────────────────────────────────
  private long totalUsers;
  private long activeUsers;
  private long lockedUsers;
  private long inactiveUsers;
  private long onlineUsers;

  // ── Message stats ──────────────────────────────────────────
  private long totalMessages;
  private long totalAiMessages;
  private long messagesLast24h;
  private long messagesLast7Days;
  private long messagesLast30Days;

  // ── Chart data ─────────────────────────────────────────────
  private List<DailyCount> messageVolume;

  private List<DailyCount> userGrowth;

  @Data
  @Builder
  public static class DailyCount {
    private String date; // ISO date "yyyy-MM-dd"
    private long count;
  }
}
