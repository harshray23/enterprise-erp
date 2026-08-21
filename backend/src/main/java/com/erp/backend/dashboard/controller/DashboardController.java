package com.erp.backend.dashboard.controller;

import com.erp.backend.dashboard.dto.DashboardSummaryResponse;
import com.erp.backend.dashboard.service.DashboardService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(
            DashboardService dashboardService
    ) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> summary() {

        return ResponseEntity.ok(
                dashboardService.getSummary()
        );
    }
}