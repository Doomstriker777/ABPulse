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
 * Represents a monitored service in the ABPulse platform.
 * Each service has a URL endpoint that is periodically health-checked.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "services")
public class Service {

    @Id
    private String id;

    @NotBlank(message = "Service name is required")
    @Indexed
    private String name;

    @NotBlank(message = "Service URL is required")
    private String url;

    private String description;

    @NotNull(message = "Service type is required")
    private ServiceType type;

    @Builder.Default
    private ServiceStatus status = ServiceStatus.UNKNOWN;

    @NotBlank(message = "Environment is required")
    @Indexed
    private String environment;

    @Builder.Default
    private int healthCheckIntervalSeconds = 300;

    @Builder.Default
    private List<String> tags = new ArrayList<>();

    private String teamId;

    private double uptimePercentage;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
