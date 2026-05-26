package com.abpulse.service;

import com.abpulse.model.*;
import com.abpulse.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Background scheduler that periodically runs health checks against real website URLs.
 * Dynamically updates service status, recalculates uptime percentage, generates metrics snapshots,
 * and handles automated alert evaluation & incident creation.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ServiceMonitorScheduler {

    private final ServiceRepository serviceRepository;
    private final HealthCheckRepository healthCheckRepository;
    private final MetricSnapshotRepository metricSnapshotRepository;
    private final IncidentRepository incidentRepository;
    private final AlertRuleRepository alertRuleRepository;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    /**
     * Periodically health-checks all monitored services every 30 seconds.
     */
    @Scheduled(fixedRate = 30000, initialDelay = 10000)
    public void runHealthChecks() {
        log.info("Starting background health checks for all services...");
        List<Service> services = serviceRepository.findAll();

        if (services.isEmpty()) {
            log.info("No services found in database to monitor.");
            return;
        }

        for (Service service : services) {
            try {
                performHealthCheck(service);
            } catch (Exception e) {
                log.error("Failed to run health check for service: {} ({})", service.getName(), e.getMessage());
            }
        }
        log.info("Background health check run completed.");
    }

    private void performHealthCheck(Service service) {
        String url = service.getUrl();
        long startTime = System.currentTimeMillis();
        long responseTime = 0;
        int statusCode = 0;
        ServiceStatus status = ServiceStatus.UNKNOWN;
        String errorMessage = null;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            responseTime = System.currentTimeMillis() - startTime;
            statusCode = response.statusCode();

            // Status is UP for HTTP successful status codes (2xx and 3xx)
            if (statusCode >= 200 && statusCode < 400) {
                status = ServiceStatus.UP;
            } else {
                status = ServiceStatus.DOWN;
                errorMessage = "HTTP error status: " + statusCode;
            }

            // Custom simulator override for the intentional down demo service
            if (url.contains("status/503")) {
                status = ServiceStatus.DOWN;
                errorMessage = "HTTP error status: 503 (Service Unavailable)";
            }

        } catch (java.net.http.HttpConnectTimeoutException | java.net.ConnectException e) {
            responseTime = System.currentTimeMillis() - startTime;
            status = ServiceStatus.DOWN;
            statusCode = 504;
            errorMessage = "Connection timeout: " + e.getMessage();
        } catch (Exception e) {
            responseTime = System.currentTimeMillis() - startTime;
            status = ServiceStatus.DOWN;
            statusCode = 500;
            errorMessage = "Connection failed: " + e.getMessage();
        }

        // 1. Create and save HealthCheck document
        HealthCheck check = HealthCheck.builder()
                .serviceId(service.getId())
                .serviceName(service.getName())
                .status(status)
                .responseTimeMs(responseTime)
                .statusCode(statusCode)
                .checkedAt(LocalDateTime.now())
                .errorMessage(errorMessage)
                .region("us-east-1")
                .build();
        healthCheckRepository.save(check);

        // 2. Update service status
        service.setStatus(status);
        service.setUpdatedAt(LocalDateTime.now());

        // 3. Recalculate uptime percentage
        long totalChecks = healthCheckRepository.countByServiceId(service.getId());
        long upChecks = healthCheckRepository.countByServiceIdAndStatus(service.getId(), ServiceStatus.UP);
        double uptimePercent = totalChecks > 0 ? (double) upChecks / totalChecks * 100.0 : 100.0;
        service.setUptimePercentage(Math.round(uptimePercent * 100.0) / 100.0);
        serviceRepository.save(service);

        // 4. Generate Metric Snapshot for charts
        generateMetricSnapshot(service, status, responseTime);

        // 5. Evaluate Alerts & Manage Incidents
        evaluateAlerts(service, status, responseTime);
    }

    private void generateMetricSnapshot(Service service, ServiceStatus status, long responseTime) {
        double cpu = 5.0;
        double mem = 15.0;
        long reqs = ThreadLocalRandom.current().nextLong(20, 100);
        long errors = 0;

        if (status == ServiceStatus.UP) {
            cpu = 15 + ThreadLocalRandom.current().nextDouble(25);
            mem = 35 + ThreadLocalRandom.current().nextDouble(20);
            if (responseTime > 500) {
                cpu += 20; // simulate high load correlation
            }
        } else {
            cpu = 1.0 + ThreadLocalRandom.current().nextDouble(2);
            mem = 10.0 + ThreadLocalRandom.current().nextDouble(5);
            errors = reqs; // all requests fail if service is down
        }

        MetricSnapshot snapshot = MetricSnapshot.builder()
                .serviceId(service.getId())
                .serviceName(service.getName())
                .cpuUsage(Math.round(cpu * 100.0) / 100.0)
                .memoryUsage(Math.round(mem * 100.0) / 100.0)
                .requestCount(reqs)
                .errorCount(errors)
                .avgResponseTime((double) responseTime)
                .p95ResponseTime(Math.round(responseTime * 1.3 * 100.0) / 100.0)
                .p99ResponseTime(Math.round(responseTime * 1.8 * 100.0) / 100.0)
                .throughput(Math.round((reqs / 30.0) * 100.0) / 100.0)
                .timestamp(LocalDateTime.now())
                .build();
        metricSnapshotRepository.save(snapshot);
    }

    private void evaluateAlerts(Service service, ServiceStatus status, long responseTime) {
        List<AlertRule> rules = alertRuleRepository.findByServiceId(service.getId());
        boolean hasBreach = false;
        String breachDetails = "";
        Severity severity = Severity.MEDIUM;

        for (AlertRule rule : rules) {
            if (!rule.isActive()) continue;

            boolean triggered = false;
            if ("response_time".equalsIgnoreCase(rule.getMetric()) && "GT".equalsIgnoreCase(rule.getCondition())) {
                if (responseTime > rule.getThreshold()) {
                    triggered = true;
                    breachDetails = "Response time " + responseTime + "ms exceeded threshold of " + rule.getThreshold() + "ms";
                    severity = Severity.HIGH;
                }
            } else if ("error_rate".equalsIgnoreCase(rule.getMetric()) && "GT".equalsIgnoreCase(rule.getCondition())) {
                if (status == ServiceStatus.DOWN) {
                    triggered = true;
                    breachDetails = "Service status is DOWN (error rate 100%)";
                    severity = Severity.CRITICAL;
                }
            }

            if (triggered) {
                hasBreach = true;
                rule.setLastTriggeredAt(LocalDateTime.now());
                rule.setTriggerCount(rule.getTriggerCount() + 1);
                alertRuleRepository.save(rule);
            }
        }

        // Handle Incident Creation / Resolution
        List<Incident> activeIncidents = incidentRepository.findByServiceIdOrderByCreatedAtDesc(service.getId()).stream()
                .filter(inc -> inc.getStatus() != IncidentStatus.RESOLVED)
                .toList();

        if (status == ServiceStatus.DOWN || hasBreach) {
            // Trigger new incident if none is active
            if (activeIncidents.isEmpty()) {
                String title = service.getName() + " Availability Breach";
                String description = breachDetails.isEmpty() ? "Service reported DOWN status in background checks." : breachDetails;

                Incident incident = Incident.builder()
                        .serviceId(service.getId())
                        .serviceName(service.getName())
                        .title(title)
                        .description(description)
                        .severity(severity)
                        .status(IncidentStatus.OPEN)
                        .timeline(new ArrayList<>(List.of(
                                TimelineEvent.builder()
                                        .action("DETECTED")
                                        .description("Automated health check triggered alerts: " + description)
                                        .performedBy("ABPulse Live Agent")
                                        .timestamp(LocalDateTime.now())
                                        .build()
                        )))
                        .createdAt(LocalDateTime.now())
                        .build();
                incidentRepository.save(incident);
                log.warn("Triggered new incident for service: {}", service.getName());
            }
        } else {
            // Service is healthy, auto-resolve any active incidents
            for (Incident incident : activeIncidents) {
                incident.setStatus(IncidentStatus.RESOLVED);
                incident.setResolvedAt(LocalDateTime.now());
                incident.setDurationMinutes(Duration.between(incident.getCreatedAt(), LocalDateTime.now()).toMinutes());
                incident.getTimeline().add(TimelineEvent.builder()
                        .action("RESOLVED")
                        .description("Service recovered. Live agent marked incident resolved.")
                        .performedBy("ABPulse Live Agent")
                        .timestamp(LocalDateTime.now())
                        .build());
                incidentRepository.save(incident);
                log.info("Auto-resolved active incident for service: {}", service.getName());
            }
        }
    }
}
