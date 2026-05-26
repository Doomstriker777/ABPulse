package com.abpulse.controller;

import com.abpulse.dto.ApiResponse;
import com.abpulse.model.HealthCheck;
import com.abpulse.service.HealthCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * REST controller for health check data retrieval and analysis.
 */
@RestController
@RequestMapping("/api/v1/health-checks")
@RequiredArgsConstructor
public class HealthCheckController {

    private final HealthCheckService healthCheckService;

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<ApiResponse<List<HealthCheck>>> getByServiceId(
            @PathVariable String serviceId,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(ApiResponse.success(
                healthCheckService.getHealthChecksByServiceId(serviceId, limit)));
    }

    @GetMapping("/service/{serviceId}/history")
    public ResponseEntity<ApiResponse<List<HealthCheck>>> getHistory(
            @PathVariable String serviceId,
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(ApiResponse.success(
                healthCheckService.getHealthCheckHistory(serviceId, hours)));
    }

    @GetMapping("/service/{serviceId}/latest")
    public ResponseEntity<ApiResponse<HealthCheck>> getLatest(@PathVariable String serviceId) {
        Optional<HealthCheck> latest = healthCheckService.getLatestHealthCheck(serviceId);
        return latest.map(hc -> ResponseEntity.ok(ApiResponse.success(hc)))
                .orElse(ResponseEntity.ok(ApiResponse.success("No health checks found", null)));
    }

    @GetMapping("/service/{serviceId}/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getStats(@PathVariable String serviceId) {
        return ResponseEntity.ok(ApiResponse.success(healthCheckService.getHealthStats(serviceId)));
    }

    @GetMapping("/service/{serviceId}/response-time-trend")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getResponseTimeTrend(
            @PathVariable String serviceId,
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(ApiResponse.success(
                healthCheckService.getResponseTimeTrend(serviceId, hours)));
    }
}
