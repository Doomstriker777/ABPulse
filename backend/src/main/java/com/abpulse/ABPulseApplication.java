package com.abpulse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * ABPulse — Real-Time Service Monitoring & Observability Platform
 *
 * A comprehensive observability solution for monitoring microservice health,
 * tracking incidents, managing alerts, and visualizing performance metrics.
 */
@SpringBootApplication
@EnableScheduling
public class ABPulseApplication {

    public static void main(String[] args) {
        SpringApplication.run(ABPulseApplication.class, args);
    }
}
