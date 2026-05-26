package com.abpulse.dto;

import com.abpulse.model.ServiceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Summarized health information for a single service.
 * Used in the service health map and overview displays.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceHealthSummary {

    private String serviceId;
    private String serviceName;
    private String serviceType;
    private String environment;
    private ServiceStatus status;
    private double uptimePercentage;
    private double avgResponseTime;
    private long lastResponseTimeMs;
    private long totalChecks;
    private long failedChecks;
    private String lastChecked;
}
