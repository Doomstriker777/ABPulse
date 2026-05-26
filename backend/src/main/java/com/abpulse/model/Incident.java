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
 * Represents an operational incident affecting one or more services.
 * Tracks the full lifecycle from detection through resolution with a timeline of events.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "incidents")
public class Incident {

    @Id
    private String id;

    @Indexed
    private String serviceId;

    private String serviceName;

    @NotBlank(message = "Incident title is required")
    private String title;

    private String description;

    @NotNull(message = "Severity is required")
    private Severity severity;

    @Builder.Default
    private IncidentStatus status = IncidentStatus.OPEN;

    @Builder.Default
    private List<TimelineEvent> timeline = new ArrayList<>();

    private String assignedTo;

    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime resolvedAt;

    private long durationMinutes;
}
