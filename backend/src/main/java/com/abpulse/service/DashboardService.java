package com.abpulse.service;

import com.abpulse.dto.DashboardOverview;
import com.abpulse.model.*;
import com.abpulse.repository.*;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Aggregates data from multiple repositories to produce
 * comprehensive dashboard overview statistics.
 * Uses MongoDB data for real-time analytics.
 */
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class DashboardService {

    private final ServiceRepository serviceRepository;
    private final IncidentRepository incidentRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final MetricSnapshotRepository metricSnapshotRepository;
    private final HealthCheckRepository healthCheckRepository;

    /**
     * Builds a complete dashboard overview with aggregated metrics.
     */
    public DashboardOverview getOverview() {
        List<Service> services = serviceRepository.findAll();

        long totalServices = services.size();
        long servicesUp = services.stream().filter(s -> s.getStatus() == ServiceStatus.UP).count();
        long servicesDown = services.stream().filter(s -> s.getStatus() == ServiceStatus.DOWN).count();
        long servicesDegraded = services.stream().filter(s -> s.getStatus() == ServiceStatus.DEGRADED).count();
        long servicesMaintenance = services.stream().filter(s -> s.getStatus() == ServiceStatus.MAINTENANCE).count();

        double avgUptime = services.stream()
                .mapToDouble(Service::getUptimePercentage)
                .average().orElse(0);

        // Get 24h metrics
        LocalDateTime dayAgo = LocalDateTime.now().minusHours(24);
        List<MetricSnapshot> snapshots24h = metricSnapshotRepository
                .findByTimestampBetweenOrderByTimestampAsc(dayAgo, LocalDateTime.now());

        long totalRequests = snapshots24h.stream().mapToLong(MetricSnapshot::getRequestCount).sum();
        long totalErrors = snapshots24h.stream().mapToLong(MetricSnapshot::getErrorCount).sum();
        double avgResponseTime = snapshots24h.stream()
                .mapToDouble(MetricSnapshot::getAvgResponseTime).average().orElse(0);

        long activeIncidents = incidentRepository.countByStatusNot(IncidentStatus.RESOLVED);
        long totalAlerts = alertRuleRepository.count();
        long activeAlerts = alertRuleRepository.countByActive(true);

        // Incidents by severity
        Map<String, Long> incidentsBySeverity = new LinkedHashMap<>();
        incidentsBySeverity.put("CRITICAL", incidentRepository.countBySeverity(Severity.CRITICAL));
        incidentsBySeverity.put("HIGH", incidentRepository.countBySeverity(Severity.HIGH));
        incidentsBySeverity.put("MEDIUM", incidentRepository.countBySeverity(Severity.MEDIUM));
        incidentsBySeverity.put("LOW", incidentRepository.countBySeverity(Severity.LOW));

        // Services by type
        Map<String, Long> servicesByType = services.stream()
                .collect(Collectors.groupingBy(s -> s.getType().name(), Collectors.counting()));

        // Services by environment
        Map<String, Long> servicesByEnvironment = services.stream()
                .collect(Collectors.groupingBy(Service::getEnvironment, Collectors.counting()));

        return DashboardOverview.builder()
                .totalServices(totalServices)
                .servicesUp(servicesUp)
                .servicesDown(servicesDown)
                .servicesDegraded(servicesDegraded)
                .servicesMaintenance(servicesMaintenance)
                .overallUptimePercentage(Math.round(avgUptime * 100.0) / 100.0)
                .avgResponseTime(Math.round(avgResponseTime * 100.0) / 100.0)
                .activeIncidents(activeIncidents)
                .totalAlerts(totalAlerts)
                .activeAlerts(activeAlerts)
                .totalRequests24h(totalRequests)
                .totalErrors24h(totalErrors)
                .errorRate(totalRequests > 0 ? Math.round((double) totalErrors / totalRequests * 10000.0) / 100.0 : 0)
                .incidentsBySeverity(incidentsBySeverity)
                .servicesByType(servicesByType)
                .servicesByEnvironment(servicesByEnvironment)
                .build();
    }

    /**
     * Returns response time trend data across all services for the specified time range.
     */
    public List<Map<String, Object>> getResponseTimeTrends(int hours) {
        LocalDateTime start = LocalDateTime.now().minusHours(hours);
        List<MetricSnapshot> snapshots = metricSnapshotRepository
                .findByTimestampBetweenOrderByTimestampAsc(start, LocalDateTime.now());

        // Group by timestamp (rounded to nearest 30 min) and compute averages
        Map<String, List<MetricSnapshot>> grouped = snapshots.stream()
                .collect(Collectors.groupingBy(s -> s.getTimestamp().toString().substring(0, 16)));

        return grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
                    List<MetricSnapshot> group = entry.getValue();
                    Map<String, Object> point = new LinkedHashMap<>();
                    point.put("timestamp", entry.getKey());
                    point.put("avgResponseTime", Math.round(group.stream().mapToDouble(MetricSnapshot::getAvgResponseTime).average().orElse(0) * 100.0) / 100.0);
                    point.put("p95ResponseTime", Math.round(group.stream().mapToDouble(MetricSnapshot::getP95ResponseTime).average().orElse(0) * 100.0) / 100.0);
                    point.put("p99ResponseTime", Math.round(group.stream().mapToDouble(MetricSnapshot::getP99ResponseTime).average().orElse(0) * 100.0) / 100.0);
                    point.put("totalRequests", group.stream().mapToLong(MetricSnapshot::getRequestCount).sum());
                    point.put("totalErrors", group.stream().mapToLong(MetricSnapshot::getErrorCount).sum());
                    return point;
                }).collect(Collectors.toList());
    }
}
