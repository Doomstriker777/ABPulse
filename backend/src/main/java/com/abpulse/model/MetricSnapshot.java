package com.abpulse.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.index.CompoundIndex;

import java.time.LocalDateTime;

/**
 * Point-in-time snapshot of infrastructure metrics for a monitored service.
 * Used for time-series analytics, trend visualization, and capacity planning.
 * Indexed on serviceId + timestamp for efficient range queries.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "metric_snapshots")
@CompoundIndex(name = "service_time_idx", def = "{'serviceId': 1, 'timestamp': -1}")
public class MetricSnapshot {

    @Id
    private String id;

    @Indexed
    private String serviceId;

    private String serviceName;

    private double cpuUsage;

    private double memoryUsage;

    private long requestCount;

    private long errorCount;

    private double avgResponseTime;

    private double p95ResponseTime;

    private double p99ResponseTime;

    private double throughput;

    @Builder.Default
    @Indexed
    private LocalDateTime timestamp = LocalDateTime.now();
}
