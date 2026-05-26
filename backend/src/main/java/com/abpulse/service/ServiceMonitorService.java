package com.abpulse.service;

import com.abpulse.dto.ServiceHealthSummary;
import com.abpulse.exception.ResourceNotFoundException;
import com.abpulse.model.HealthCheck;
import com.abpulse.model.Service;
import com.abpulse.model.ServiceStatus;
import com.abpulse.repository.HealthCheckRepository;
import com.abpulse.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Business logic for managing monitored services.
 * Handles CRUD operations, search, and health summary aggregation.
 */
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class ServiceMonitorService {

    private final ServiceRepository serviceRepository;
    private final HealthCheckRepository healthCheckRepository;

    public List<Service> getAllServices() {
        return serviceRepository.findAll();
    }

    public Service getServiceById(String id) {
        return serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", "id", id));
    }

    public Service createService(Service service) {
        service.setCreatedAt(LocalDateTime.now());
        service.setUpdatedAt(LocalDateTime.now());
        return serviceRepository.save(service);
    }

    public Service updateService(String id, Service serviceDetails) {
        Service service = getServiceById(id);
        service.setName(serviceDetails.getName());
        service.setUrl(serviceDetails.getUrl());
        service.setDescription(serviceDetails.getDescription());
        service.setType(serviceDetails.getType());
        service.setEnvironment(serviceDetails.getEnvironment());
        service.setHealthCheckIntervalSeconds(serviceDetails.getHealthCheckIntervalSeconds());
        service.setTags(serviceDetails.getTags());
        service.setTeamId(serviceDetails.getTeamId());
        service.setUpdatedAt(LocalDateTime.now());
        return serviceRepository.save(service);
    }

    public void deleteService(String id) {
        Service service = getServiceById(id);
        healthCheckRepository.deleteByServiceId(id);
        serviceRepository.delete(service);
    }

    public List<Service> searchServices(String query) {
        return serviceRepository.searchByName(query);
    }

    public List<Service> getServicesByStatus(ServiceStatus status) {
        return serviceRepository.findByStatus(status);
    }

    public List<Service> getServicesByEnvironment(String environment) {
        return serviceRepository.findByEnvironment(environment);
    }

    public List<ServiceHealthSummary> getServiceHealthMap() {
        List<Service> services = serviceRepository.findAll();
        return services.stream().map(service -> {
            long totalChecks = healthCheckRepository.countByServiceId(service.getId());
            long upChecks = healthCheckRepository.countByServiceIdAndStatus(service.getId(), ServiceStatus.UP);
            double uptimePercent = totalChecks > 0 ? (double) upChecks / totalChecks * 100 : 0;

            HealthCheck latest = healthCheckRepository
                    .findFirstByServiceIdOrderByCheckedAtDesc(service.getId())
                    .orElse(null);

            return ServiceHealthSummary.builder()
                    .serviceId(service.getId())
                    .serviceName(service.getName())
                    .serviceType(service.getType().name())
                    .environment(service.getEnvironment())
                    .status(service.getStatus())
                    .uptimePercentage(Math.round(uptimePercent * 100.0) / 100.0)
                    .avgResponseTime(latest != null ? latest.getResponseTimeMs() : 0)
                    .lastResponseTimeMs(latest != null ? latest.getResponseTimeMs() : 0)
                    .totalChecks(totalChecks)
                    .failedChecks(totalChecks - upChecks)
                    .lastChecked(latest != null ? latest.getCheckedAt().toString() : "Never")
                    .build();
        }).collect(Collectors.toList());
    }
}
