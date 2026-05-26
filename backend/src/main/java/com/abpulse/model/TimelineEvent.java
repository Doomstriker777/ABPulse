package com.abpulse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Embedded document representing a single event in an incident's timeline.
 * Used within the Incident document to track the full lifecycle of an incident.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimelineEvent {

    private String action;
    private String description;
    private String performedBy;
    private LocalDateTime timestamp;
}
