package com.abpulse.service;

import com.abpulse.model.MetricSnapshot;
import com.abpulse.repository.MetricSnapshotRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Business logic for metric snapshot retrieval and analytics.
 * Provides time-series data for charts and visualizations.
 */
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class MetricService {

    private final MetricSnapshotRepository metricSnapshotRepository;

    public List<MetricSnapshot> getMetricsByServiceId(String serviceId, int hours) {
        LocalDateTime start = LocalDateTime.now().minusHours(hours);
        return metricSnapshotRepository.findByServiceIdAndTimestampBetweenOrderByTimestampAsc(
                serviceId, start, LocalDateTime.now());
    }

    public MetricSnapshot getLatestMetrics(String serviceId) {
        return metricSnapshotRepository.findFirstByServiceIdOrderByTimestampDesc(serviceId);
    }

    /**
     * Returns CPU & memory trends for a service over the specified time range.
     */
    public List<Map<String, Object>> getResourceTrends(String serviceId, int hours) {
        List<MetricSnapshot> snapshots = getMetricsByServiceId(serviceId, hours);
        return snapshots.stream().map(s -> {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("timestamp", s.getTimestamp().toString());
            point.put("cpuUsage", s.getCpuUsage());
            point.put("memoryUsage", s.getMemoryUsage());
            point.put("requestCount", s.getRequestCount());
            point.put("errorCount", s.getErrorCount());
            return point;
        }).collect(Collectors.toList());
    }

    /**
     * Returns aggregated metrics across all services for the analytics dashboard.
     */
    public Map<String, Object> getAggregatedMetrics(int hours) {
        LocalDateTime start = LocalDateTime.now().minusHours(hours);
        List<MetricSnapshot> snapshots = metricSnapshotRepository
                .findByTimestampBetweenOrderByTimestampAsc(start, LocalDateTime.now());

        double avgCpu = snapshots.stream().mapToDouble(MetricSnapshot::getCpuUsage).average().orElse(0);
        double avgMemory = snapshots.stream().mapToDouble(MetricSnapshot::getMemoryUsage).average().orElse(0);
        long totalRequests = snapshots.stream().mapToLong(MetricSnapshot::getRequestCount).sum();
        long totalErrors = snapshots.stream().mapToLong(MetricSnapshot::getErrorCount).sum();
        double avgResponseTime = snapshots.stream().mapToDouble(MetricSnapshot::getAvgResponseTime).average().orElse(0);

        // Group by service for per-service breakdown
        Map<String, List<MetricSnapshot>> byService = snapshots.stream()
                .collect(Collectors.groupingBy(MetricSnapshot::getServiceId));

        List<Map<String, Object>> serviceBreakdown = byService.entrySet().stream().map(entry -> {
            List<MetricSnapshot> serviceSnapshots = entry.getValue();
            Map<String, Object> breakdown = new LinkedHashMap<>();
            breakdown.put("serviceId", entry.getKey());
            breakdown.put("serviceName", serviceSnapshots.get(0).getServiceName());
            breakdown.put("avgCpu", Math.round(serviceSnapshots.stream().mapToDouble(MetricSnapshot::getCpuUsage).average().orElse(0) * 100.0) / 100.0);
            breakdown.put("avgMemory", Math.round(serviceSnapshots.stream().mapToDouble(MetricSnapshot::getMemoryUsage).average().orElse(0) * 100.0) / 100.0);
            breakdown.put("totalRequests", serviceSnapshots.stream().mapToLong(MetricSnapshot::getRequestCount).sum());
            breakdown.put("totalErrors", serviceSnapshots.stream().mapToLong(MetricSnapshot::getErrorCount).sum());
            breakdown.put("avgResponseTime", Math.round(serviceSnapshots.stream().mapToDouble(MetricSnapshot::getAvgResponseTime).average().orElse(0) * 100.0) / 100.0);
            return breakdown;
        }).collect(Collectors.toList());

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("avgCpuUsage", Math.round(avgCpu * 100.0) / 100.0);
        result.put("avgMemoryUsage", Math.round(avgMemory * 100.0) / 100.0);
        result.put("totalRequests", totalRequests);
        result.put("totalErrors", totalErrors);
        result.put("errorRate", totalRequests > 0 ? Math.round((double) totalErrors / totalRequests * 10000.0) / 100.0 : 0);
        result.put("avgResponseTime", Math.round(avgResponseTime * 100.0) / 100.0);
        result.put("serviceBreakdown", serviceBreakdown);
        return result;
    }
}
