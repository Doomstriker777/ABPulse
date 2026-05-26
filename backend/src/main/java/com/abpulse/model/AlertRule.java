package com.abpulse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Defines a threshold-based alert rule for a monitored service.
 * When a metric breaches the configured threshold, the alert triggers
 * and notifications are sent through the configured channels.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "alert_rules")
public class AlertRule {

    @Id
    private String id;

    @Indexed
    private String serviceId;

    private String serviceName;

    @NotBlank(message = "Alert name is required")
    private String name;

    @NotBlank(message = "Metric is required")
    private String metric; // response_time, error_rate, cpu_usage, memory_usage

    @NotBlank(message = "Condition is required")
    private String condition; // GT, LT, EQ

    @NotNull(message = "Threshold is required")
    private Double threshold;

    @Builder.Default
    private boolean active = true;

    @Builder.Default
    private List<String> channels = new ArrayList<>(); // EMAIL, SLACK, WEBHOOK, SMS

    @Builder.Default
    private int triggerCount = 0;

    private LocalDateTime lastTriggeredAt;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
