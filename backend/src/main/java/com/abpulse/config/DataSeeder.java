package com.abpulse.config;

import com.abpulse.model.*;
import com.abpulse.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Seeds the MongoDB database with realistic demo data on application startup.
 * Generates services, health checks, incidents, alerts, teams, and metric snapshots
 * to provide a rich data set for the frontend dashboard visualizations.
 *
 * Only seeds data if the services collection is empty (idempotent).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final ServiceRepository serviceRepository;
    private final HealthCheckRepository healthCheckRepository;
    private final IncidentRepository incidentRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final TeamRepository teamRepository;
    private final MetricSnapshotRepository metricSnapshotRepository;

    @Override
    public void run(String... args) {
        if (serviceRepository.count() > 0) {
            log.info("Database already seeded. Skipping data seeder.");
            return;
        }

        log.info("Seeding database with demo data...");

        List<Team> teams = seedTeams();
        List<Service> services = seedServices(teams);
        seedHealthChecks(services);
        seedMetricSnapshots(services);
        seedIncidents(services);
        seedAlertRules(services);

        log.info("Database seeding completed successfully!");
    }

    private List<Team> seedTeams() {
        List<Team> teams = new ArrayList<>();

        teams.add(Team.builder()
                .name("Platform Engineering")
                .department("Engineering")
                .description("Core platform infrastructure and developer tooling team")
                .members(Arrays.asList(
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Arjun Mehta").role("Tech Lead").email("arjun.mehta@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=arjun").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Sara Chen").role("Senior Engineer").email("sara.chen@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=sara").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("David Kim").role("Backend Engineer").email("david.kim@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=david").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Priya Sharma").role("SRE").email("priya.sharma@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=priya").build()
                ))
                .build());

        teams.add(Team.builder()
                .name("Backend Services")
                .department("Engineering")
                .description("Microservices development and API gateway management")
                .members(Arrays.asList(
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Marcus Johnson").role("Engineering Manager").email("marcus.j@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=marcus").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Elena Rodriguez").role("Senior Engineer").email("elena.r@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=elena").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Raj Patel").role("Backend Engineer").email("raj.p@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=raj").build()
                ))
                .build());

        teams.add(Team.builder()
                .name("DevOps & SRE")
                .department("Operations")
                .description("Site reliability, CI/CD pipelines, and infrastructure automation")
                .members(Arrays.asList(
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Alex Turner").role("SRE Lead").email("alex.t@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=alex").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Yuki Tanaka").role("DevOps Engineer").email("yuki.t@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=yuki").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("James O'Brien").role("Cloud Architect").email("james.ob@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=james").build()
                ))
                .build());

        teams.add(Team.builder()
                .name("Data Engineering")
                .department("Data")
                .description("Data pipelines, analytics infrastructure, and ML operations")
                .members(Arrays.asList(
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Lisa Wang").role("Data Lead").email("lisa.w@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=lisa").build(),
                        TeamMember.builder().id(UUID.randomUUID().toString()).name("Omar Hassan").role("ML Engineer").email("omar.h@abpulse.io").avatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=omar").build()
                ))
                .build());

        return teamRepository.saveAll(teams);
    }

    private List<Service> seedServices(List<Team> teams) {
        List<Service> services = new ArrayList<>();

        services.add(Service.builder()
                .name("GitHub Web Portal").url("https://github.com")
                .description("The main GitHub website frontend and web platform interface")
                .type(ServiceType.WEB).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(60).tags(Arrays.asList("github", "frontend", "critical"))
                .teamId(teams.get(2).getId()).uptimePercentage(99.97).build());

        services.add(Service.builder()
                .name("GitHub REST API").url("https://api.github.com")
                .description("Public REST endpoints for programmatic access to repos, users, and actions")
                .type(ServiceType.API).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(120).tags(Arrays.asList("api", "rest", "critical"))
                .teamId(teams.get(1).getId()).uptimePercentage(99.99).build());

        services.add(Service.builder()
                .name("GitHub Pages").url("https://pages.github.com")
                .description("Static site hosting platform for user, organization, and project pages")
                .type(ServiceType.WEB).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(180).tags(Arrays.asList("pages", "static-hosting"))
                .teamId(teams.get(0).getId()).uptimePercentage(98.45).build());

        services.add(Service.builder()
                .name("GitHub Search API").url("https://api.github.com/search/repositories?q=abpulse")
                .description("Advanced code, repository, and user query index service")
                .type(ServiceType.MICROSERVICE).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(300).tags(Arrays.asList("search", "indexer", "elastic"))
                .teamId(teams.get(0).getId()).uptimePercentage(99.82).build());

        services.add(Service.builder()
                .name("GitHub Gist Service").url("https://gist.github.com")
                .description("Simple pastebin repository management interface for code snippet sharing")
                .type(ServiceType.WEB).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(120).tags(Arrays.asList("gist", "snippets"))
                .teamId(teams.get(1).getId()).uptimePercentage(99.91).build());

        services.add(Service.builder()
                .name("GitHub Status Aggregator").url("https://www.githubstatus.com")
                .description("Consolidated endpoint for service availability status reports")
                .type(ServiceType.DATABASE).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(60).tags(Arrays.asList("status", "aggregator"))
                .teamId(teams.get(2).getId()).uptimePercentage(99.995).build());

        services.add(Service.builder()
                .name("GitHub Raw Content CDN").url("https://raw.githubusercontent.com")
                .description("Global fast delivery CDN edge server for raw repository content files")
                .type(ServiceType.CDN).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(300).tags(Arrays.asList("cdn", "raw-content"))
                .teamId(teams.get(2).getId()).uptimePercentage(99.98).build());

        services.add(Service.builder()
                .name("GitHub Copilot Service").url("https://api.github.com/users/octocat")
                .description("Retrieval endpoint for copilot configurations and profiles")
                .type(ServiceType.ML_SERVICE).status(ServiceStatus.DEGRADED).environment("STAGING")
                .healthCheckIntervalSeconds(600).tags(Arrays.asList("ml", "copilot", "llm"))
                .teamId(teams.get(3).getId()).uptimePercentage(95.20).build());

        services.add(Service.builder()
                .name("GitHub Packages Registry").url("https://npm.pkg.github.com")
                .description("Software package hosting service supporting npm, Maven, NuGet, and Docker containers")
                .type(ServiceType.MICROSERVICE).status(ServiceStatus.UP).environment("PRODUCTION")
                .healthCheckIntervalSeconds(180).tags(Arrays.asList("registry", "packages"))
                .teamId(teams.get(1).getId()).uptimePercentage(99.87).build());

        services.add(Service.builder()
                .name("GitHub Actions Runners").url("https://httpbin.org/status/503")
                .description("Hosted orchestration environment for CI/CD runners cluster")
                .type(ServiceType.MICROSERVICE).status(ServiceStatus.DOWN).environment("PRODUCTION")
                .healthCheckIntervalSeconds(120).tags(Arrays.asList("actions", "runners", "critical"))
                .teamId(teams.get(2).getId()).uptimePercentage(97.30).build());

        // Update team service counts
        Map<String, Integer> teamServiceCounts = new HashMap<>();
        for (Service service : services) {
            teamServiceCounts.merge(service.getTeamId(), 1, Integer::sum);
        }
        for (Team team : teams) {
            team.setServiceCount(teamServiceCounts.getOrDefault(team.getId(), 0));
            teamRepository.save(team);
        }

        return serviceRepository.saveAll(services);
    }

    private void seedHealthChecks(List<Service> services) {
        List<HealthCheck> healthChecks = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Service service : services) {
            // Generate health checks for the past 24 hours at 30-minute intervals
            for (int i = 48; i >= 0; i--) {
                LocalDateTime checkTime = now.minusMinutes(i * 30L);
                ServiceStatus status = determineHealthStatus(service.getStatus(), i);
                long responseTime = generateResponseTime(service.getType(), status);

                healthChecks.add(HealthCheck.builder()
                        .serviceId(service.getId())
                        .serviceName(service.getName())
                        .status(status)
                        .responseTimeMs(responseTime)
                        .statusCode(status == ServiceStatus.DOWN ? 503 : (status == ServiceStatus.DEGRADED ? 200 : 200))
                        .checkedAt(checkTime)
                        .errorMessage(status == ServiceStatus.DOWN ? "Connection refused: " + service.getUrl() : null)
                        .region("us-east-1")
                        .build());
            }
        }

        healthCheckRepository.saveAll(healthChecks);
        log.info("Seeded {} health checks", healthChecks.size());
    }

    private void seedMetricSnapshots(List<Service> services) {
        List<MetricSnapshot> snapshots = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        for (Service service : services) {
            double baseCpu = 20 + ThreadLocalRandom.current().nextDouble(40);
            double baseMemory = 30 + ThreadLocalRandom.current().nextDouble(35);
            long baseRequests = 500 + ThreadLocalRandom.current().nextLong(3000);

            for (int i = 48; i >= 0; i--) {
                LocalDateTime snapTime = now.minusMinutes(i * 30L);
                double cpuVariation = ThreadLocalRandom.current().nextDouble(-10, 15);
                double memVariation = ThreadLocalRandom.current().nextDouble(-5, 10);
                long reqVariation = ThreadLocalRandom.current().nextLong(-200, 500);

                double cpu = Math.max(5, Math.min(98, baseCpu + cpuVariation));
                double mem = Math.max(10, Math.min(95, baseMemory + memVariation));
                long reqs = Math.max(100, baseRequests + reqVariation);
                long errors = (long) (reqs * ThreadLocalRandom.current().nextDouble(0.001, 0.05));
                double avgRT = generateResponseTime(service.getType(), service.getStatus()) + ThreadLocalRandom.current().nextDouble(-20, 30);

                snapshots.add(MetricSnapshot.builder()
                        .serviceId(service.getId())
                        .serviceName(service.getName())
                        .cpuUsage(Math.round(cpu * 100.0) / 100.0)
                        .memoryUsage(Math.round(mem * 100.0) / 100.0)
                        .requestCount(reqs)
                        .errorCount(errors)
                        .avgResponseTime(Math.max(10, Math.round(avgRT * 100.0) / 100.0))
                        .p95ResponseTime(Math.max(15, Math.round(avgRT * 1.5 * 100.0) / 100.0))
                        .p99ResponseTime(Math.max(20, Math.round(avgRT * 2.2 * 100.0) / 100.0))
                        .throughput(Math.round((reqs / 1800.0) * 100.0) / 100.0)
                        .timestamp(snapTime)
                        .build());
            }
        }

        metricSnapshotRepository.saveAll(snapshots);
        log.info("Seeded {} metric snapshots", snapshots.size());
    }

    private void seedIncidents(List<Service> services) {
        List<Incident> incidents = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // Active incident: GitHub Actions outage
        Service emailService = services.stream()
                .filter(s -> s.getName().contains("Actions")).findFirst().orElse(services.get(0));
        incidents.add(Incident.builder()
                .serviceId(emailService.getId()).serviceName(emailService.getName())
                .title("GitHub Actions Runner Provisioning Outage")
                .description("Automated workflow runner cluster is unreachable. Builds and deployments are stuck in queue. SRE team investigating virtual machine scale sets.")
                .severity(Severity.CRITICAL).status(IncidentStatus.INVESTIGATING)
                .timeline(Arrays.asList(
                        TimelineEvent.builder().action("DETECTED").description("Automated health check detected service DOWN status").performedBy("ABPulse Live Agent").timestamp(now.minusHours(2)).build(),
                        TimelineEvent.builder().action("ALERTED").description("On-call engineer notified via PagerDuty and Slack").performedBy("Alert System").timestamp(now.minusHours(2).plusMinutes(1)).build(),
                        TimelineEvent.builder().action("INVESTIGATING").description("SRE team investigating Azure Scale Set API failures").performedBy("Alex Turner").timestamp(now.minusHours(1).plusMinutes(45)).build()
                ))
                .assignedTo("Alex Turner")
                .createdAt(now.minusHours(2)).build());

        // Active incident: GitHub Pages degraded
        Service notifyService = services.stream()
                .filter(s -> s.getName().contains("Pages")).findFirst().orElse(services.get(1));
        incidents.add(Incident.builder()
                .serviceId(notifyService.getId()).serviceName(notifyService.getName())
                .title("GitHub Pages Custom Domains SSL Failures")
                .description("Elevated latency in DNS resolution and SSL certificate provisioning for custom domains. Main pages.github.com subdomain unaffected.")
                .severity(Severity.HIGH).status(IncidentStatus.IDENTIFIED)
                .timeline(Arrays.asList(
                        TimelineEvent.builder().action("DETECTED").description("Response time threshold breached (>2000ms avg)").performedBy("ABPulse Live Agent").timestamp(now.minusHours(5)).build(),
                        TimelineEvent.builder().action("INVESTIGATING").description("Checking Let's Encrypt certificate renewal requests queue").performedBy("Marcus Johnson").timestamp(now.minusHours(4).plusMinutes(30)).build(),
                        TimelineEvent.builder().action("IDENTIFIED").description("Root cause: Let's Encrypt rate-limiting threshold hit on custom domains proxy").performedBy("Elena Rodriguez").timestamp(now.minusHours(3)).build()
                ))
                .assignedTo("Elena Rodriguez")
                .createdAt(now.minusHours(5)).build());

        // Resolved incident: GitHub Web Portal latency
        Service paymentService = services.stream()
                .filter(s -> s.getName().contains("Portal")).findFirst().orElse(services.get(2));
        incidents.add(Incident.builder()
                .serviceId(paymentService.getId()).serviceName(paymentService.getName())
                .title("GitHub Web Portal Slow Loading Times")
                .description("Intermittent network latency affecting dashboard page loading for European users due to transatlantic fiber degradations.")
                .severity(Severity.MEDIUM).status(IncidentStatus.RESOLVED)
                .timeline(Arrays.asList(
                        TimelineEvent.builder().action("DETECTED").description("Latency exceeded 500ms warning threshold").performedBy("ABPulse Live Agent").timestamp(now.minusDays(1).minusHours(3)).build(),
                        TimelineEvent.builder().action("INVESTIGATING").description("Correlating traffic routing reports with Cloudflare edge logs").performedBy("Raj Patel").timestamp(now.minusDays(1).minusHours(2)).build(),
                        TimelineEvent.builder().action("IDENTIFIED").description("Fiber optic line cut in Irish Sea routing traffic back to US East").performedBy("Raj Patel").timestamp(now.minusDays(1).minusHours(1)).build(),
                        TimelineEvent.builder().action("RESOLVED").description("Rerouted traffic through auxiliary undersea cable. All response times normalized.").performedBy("Arjun Mehta").timestamp(now.minusDays(1)).build()
                ))
                .assignedTo("Arjun Mehta")
                .createdAt(now.minusDays(1).minusHours(3))
                .resolvedAt(now.minusDays(1))
                .durationMinutes(180).build());

        // Resolved incident: GitHub Search API
        Service searchService = services.stream()
                .filter(s -> s.getName().contains("Search")).findFirst().orElse(services.get(3));
        incidents.add(Incident.builder()
                .serviceId(searchService.getId()).serviceName(searchService.getName())
                .title("GitHub Search API replication lag")
                .description("Elasticsearch search replica shards falling behind primary index by >30 seconds, causing stale repository search results.")
                .severity(Severity.LOW).status(IncidentStatus.RESOLVED)
                .timeline(Arrays.asList(
                        TimelineEvent.builder().action("DETECTED").description("Replication lag exceeded 30s threshold").performedBy("ABPulse Live Agent").timestamp(now.minusDays(2)).build(),
                        TimelineEvent.builder().action("RESOLVED").description("Increased replica shard counts and rebalanced cluster").performedBy("David Kim").timestamp(now.minusDays(2).plusHours(2)).build()
                ))
                .assignedTo("David Kim")
                .createdAt(now.minusDays(2))
                .resolvedAt(now.minusDays(2).plusHours(2))
                .durationMinutes(120).build());

        incidentRepository.saveAll(incidents);
        log.info("Seeded {} incidents", incidents.size());
    }

    private void seedAlertRules(List<Service> services) {
        List<AlertRule> alerts = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        alerts.add(AlertRule.builder()
                .serviceId(services.get(0).getId()).serviceName(services.get(0).getName())
                .name("Web Portal High Latency").metric("response_time").condition("GT").threshold(500.0)
                .active(true).channels(Arrays.asList("SLACK", "EMAIL", "SMS"))
                .triggerCount(3).lastTriggeredAt(now.minusHours(6)).build());

        alerts.add(AlertRule.builder()
                .serviceId(services.get(1).getId()).serviceName(services.get(1).getName())
                .name("REST API Service Down").metric("error_rate").condition("GT").threshold(5.0)
                .active(true).channels(Arrays.asList("SLACK", "EMAIL"))
                .triggerCount(0).build());

        alerts.add(AlertRule.builder()
                .serviceId(services.get(3).getId()).serviceName(services.get(3).getName())
                .name("Search API Lag").metric("response_time").condition("GT").threshold(800.0)
                .active(true).channels(Arrays.asList("SLACK"))
                .triggerCount(7).lastTriggeredAt(now.minusHours(2)).build());

        alerts.add(AlertRule.builder()
                .serviceId(services.get(5).getId()).serviceName(services.get(5).getName())
                .name("Status Aggregator Downtime").metric("error_rate").condition("GT").threshold(1.0)
                .active(true).channels(Arrays.asList("SLACK", "EMAIL", "SMS", "WEBHOOK"))
                .triggerCount(1).lastTriggeredAt(now.minusDays(3)).build());

        alerts.add(AlertRule.builder()
                .serviceId(services.get(8).getId()).serviceName(services.get(8).getName())
                .name("Packages Registry Slow Queries").metric("response_time").condition("GT").threshold(1000.0)
                .active(true).channels(Arrays.asList("SLACK", "EMAIL"))
                .triggerCount(12).lastTriggeredAt(now.minusHours(1)).build());

        alerts.add(AlertRule.builder()
                .serviceId(services.get(9).getId()).serviceName(services.get(9).getName())
                .name("Actions Runners Failure Rate").metric("error_rate").condition("GT").threshold(1.0)
                .active(true).channels(Arrays.asList("SLACK", "EMAIL", "SMS"))
                .triggerCount(24).lastTriggeredAt(now.minusMinutes(30)).build());

        alertRuleRepository.saveAll(alerts);
        log.info("Seeded {} alert rules", alerts.size());
    }

    private ServiceStatus determineHealthStatus(ServiceStatus baseStatus, int timeOffset) {
        if (baseStatus == ServiceStatus.DOWN && timeOffset < 4) return ServiceStatus.DOWN;
        if (baseStatus == ServiceStatus.DEGRADED && timeOffset < 10) return ServiceStatus.DEGRADED;
        if (baseStatus == ServiceStatus.MAINTENANCE) return ServiceStatus.MAINTENANCE;

        // Occasionally inject degradation in the history for realism
        double rand = ThreadLocalRandom.current().nextDouble();
        if (rand < 0.02) return ServiceStatus.DOWN;
        if (rand < 0.06) return ServiceStatus.DEGRADED;
        return ServiceStatus.UP;
    }

    private long generateResponseTime(ServiceType type, ServiceStatus status) {
        if (status == ServiceStatus.DOWN) return 0;
        if (status == ServiceStatus.DEGRADED)
            return 800 + ThreadLocalRandom.current().nextLong(1500);

        return switch (type) {
            case API -> 40 + ThreadLocalRandom.current().nextLong(160);
            case MICROSERVICE -> 20 + ThreadLocalRandom.current().nextLong(80);
            case DATABASE -> 5 + ThreadLocalRandom.current().nextLong(30);
            case CDN -> 10 + ThreadLocalRandom.current().nextLong(40);
            case CACHE -> 1 + ThreadLocalRandom.current().nextLong(10);
            case ML_SERVICE -> 100 + ThreadLocalRandom.current().nextLong(500);
            default -> 30 + ThreadLocalRandom.current().nextLong(120);
        };
    }
}
