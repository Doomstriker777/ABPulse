package com.abpulse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import java.time.LocalDateTime;

/**
 * Records the result of a single health check against a monitored service.
 * Stores response time, status code, and any error messages for historical analysis.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "health_checks")
public class HealthCheck {

    @Id
    private String id;

    @Indexed
    private String serviceId;

    private String serviceName;

    private ServiceStatus status;

    private long responseTimeMs;

    private int statusCode;

    @Builder.Default
    @Indexed
    private LocalDateTime checkedAt = LocalDateTime.now();

    private String errorMessage;

    private String region;
}
