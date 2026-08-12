package com.instalk.backend.controller;

import com.instalk.backend.dto.admin.DashboardStatsResponse;
import com.instalk.backend.service.AdminDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/dashboard")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
public class AdminDashboardController {

  private final AdminDashboardService adminDashboardService;

  /** GET /api/admin/dashboard */
  @GetMapping
  public ResponseEntity<DashboardStatsResponse> getStats() {
    return ResponseEntity.ok(adminDashboardService.getStats());
  }
}
