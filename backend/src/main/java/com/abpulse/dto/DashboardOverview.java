package com.abpulse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Aggregated dashboard overview data combining key metrics from all services.
 * Used by the Dashboard controller to serve the main overview page.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardOverview {

    private long totalServices;
    private long servicesUp;
    private long servicesDown;
    private long servicesDegraded;
    private long servicesMaintenance;
    private double overallUptimePercentage;
    private double avgResponseTime;
    private long activeIncidents;
    private long totalAlerts;
    private long activeAlerts;
    private long totalRequests24h;
    private long totalErrors24h;
    private double errorRate;
    private Map<String, Long> incidentsBySeverity;
    private Map<String, Long> servicesByType;
    private Map<String, Long> servicesByEnvironment;
}
