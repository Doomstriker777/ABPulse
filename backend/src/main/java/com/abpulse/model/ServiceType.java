package com.abpulse.model;

/**
 * Classification of monitored services by their architectural role.
 */
public enum ServiceType {
    API,
    WEB,
    DATABASE,
    MICROSERVICE,
    MESSAGE_QUEUE,
    CACHE,
    CDN,
    ML_SERVICE
}
