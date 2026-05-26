package com.abpulse.controller;

import com.abpulse.dto.ApiResponse;
import com.abpulse.dto.DashboardOverview;
import com.abpulse.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for the main dashboard, providing aggregated
 * overview statistics and trend data for visualizations.
 */
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<DashboardOverview>> getOverview() {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getOverview()));
    }

    @GetMapping("/response-time-trends")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getResponseTimeTrends(
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(ApiResponse.success(dashboardService.getResponseTimeTrends(hours)));
    }
}
