package com.abpulse.controller;

import com.abpulse.dto.ApiResponse;
import com.abpulse.model.MetricSnapshot;
import com.abpulse.service.MetricService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for infrastructure metrics and analytics data.
 */
@RestController
@RequestMapping("/api/v1/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricService metricService;

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<ApiResponse<List<MetricSnapshot>>> getMetricsByService(
            @PathVariable String serviceId,
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(ApiResponse.success(metricService.getMetricsByServiceId(serviceId, hours)));
    }

    @GetMapping("/service/{serviceId}/latest")
    public ResponseEntity<ApiResponse<MetricSnapshot>> getLatestMetrics(@PathVariable String serviceId) {
        return ResponseEntity.ok(ApiResponse.success(metricService.getLatestMetrics(serviceId)));
    }

    @GetMapping("/service/{serviceId}/resources")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> getResourceTrends(
            @PathVariable String serviceId,
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(ApiResponse.success(metricService.getResourceTrends(serviceId, hours)));
    }

    @GetMapping("/aggregated")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAggregatedMetrics(
            @RequestParam(defaultValue = "24") int hours) {
        return ResponseEntity.ok(ApiResponse.success(metricService.getAggregatedMetrics(hours)));
    }
}
