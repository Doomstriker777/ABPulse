package com.abpulse.model;

/**
 * Represents the current operational status of a monitored service.
 */
public enum ServiceStatus {
    UP,
    DOWN,
    DEGRADED,
    MAINTENANCE,
    UNKNOWN
}
