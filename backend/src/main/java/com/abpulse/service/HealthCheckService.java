package com.abpulse.service;

import com.abpulse.model.HealthCheck;
import com.abpulse.model.ServiceStatus;
import com.abpulse.repository.HealthCheckRepository;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Business logic for health check data retrieval and analysis.
 */
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;

    public List<HealthCheck> getHealthChecksByServiceId(String serviceId, int limit) {
        return healthCheckRepository.findByServiceIdOrderByCheckedAtDesc(
                serviceId, PageRequest.of(0, limit));
    }

    public List<HealthCheck> getHealthCheckHistory(String serviceId, int hours) {
        LocalDateTime start = LocalDateTime.now().minusHours(hours);
        return healthCheckRepository.findByServiceIdAndCheckedAtBetweenOrderByCheckedAtAsc(
                serviceId, start, LocalDateTime.now());
    }

    public Optional<HealthCheck> getLatestHealthCheck(String serviceId) {
        return healthCheckRepository.findFirstByServiceIdOrderByCheckedAtDesc(serviceId);
    }

    /**
     * Returns aggregated health stats for a service:
     * total checks, uptime %, avg response time, etc.
     */
    public Map<String, Object> getHealthStats(String serviceId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime dayAgo = now.minusHours(24);

        List<HealthCheck> checks = healthCheckRepository
                .findByServiceIdAndCheckedAtBetweenOrderByCheckedAtAsc(serviceId, dayAgo, now);

        long total = checks.size();
        long upCount = checks.stream().filter(c -> c.getStatus() == ServiceStatus.UP).count();
        double avgResponseTime = checks.stream()
                .mapToLong(HealthCheck::getResponseTimeMs)
                .average().orElse(0);
        long maxResponseTime = checks.stream()
                .mapToLong(HealthCheck::getResponseTimeMs)
                .max().orElse(0);
        long minResponseTime = checks.stream()
                .filter(c -> c.getResponseTimeMs() > 0)
                .mapToLong(HealthCheck::getResponseTimeMs)
                .min().orElse(0);

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("serviceId", serviceId);
        stats.put("totalChecks24h", total);
        stats.put("upCount", upCount);
        stats.put("downCount", total - upCount);
        stats.put("uptimePercentage", total > 0 ? Math.round((double) upCount / total * 10000.0) / 100.0 : 0);
        stats.put("avgResponseTimeMs", Math.round(avgResponseTime * 100.0) / 100.0);
        stats.put("maxResponseTimeMs", maxResponseTime);
        stats.put("minResponseTimeMs", minResponseTime);
        return stats;
    }

    /**
     * Returns response time trend data for charting.
     */
    public List<Map<String, Object>> getResponseTimeTrend(String serviceId, int hours) {
        LocalDateTime start = LocalDateTime.now().minusHours(hours);
        List<HealthCheck> checks = healthCheckRepository
                .findByServiceIdAndCheckedAtBetweenOrderByCheckedAtAsc(serviceId, start, LocalDateTime.now());

        return checks.stream().map(check -> {
            Map<String, Object> point = new LinkedHashMap<>();
            point.put("timestamp", check.getCheckedAt().toString());
            point.put("responseTimeMs", check.getResponseTimeMs());
            point.put("status", check.getStatus().name());
            return point;
        }).collect(Collectors.toList());
    }
}
