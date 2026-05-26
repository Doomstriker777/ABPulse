package com.abpulse.service;

import com.abpulse.exception.ResourceNotFoundException;
import com.abpulse.model.*;
import com.abpulse.repository.IncidentRepository;
import com.abpulse.repository.ServiceRepository;
import lombok.RequiredArgsConstructor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for incident lifecycle management.
 * Handles creation, timeline updates, resolution, and querying.
 */
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;
    private final ServiceRepository serviceRepository;

    public List<Incident> getAllIncidents() {
        return incidentRepository.findAll();
    }

    public Incident getIncidentById(String id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Incident", "id", id));
    }

    public Incident createIncident(Incident incident) {
        incident.setCreatedAt(LocalDateTime.now());
        incident.setStatus(IncidentStatus.OPEN);
        incident.getTimeline().add(TimelineEvent.builder()
                .action("CREATED")
                .description("Incident created")
                .performedBy("System")
                .timestamp(LocalDateTime.now())
                .build());
        return incidentRepository.save(incident);
    }

    public List<Incident> getActiveIncidents() {
        return incidentRepository.findByStatusNotOrderByCreatedAtDesc(IncidentStatus.RESOLVED);
    }

    public List<Incident> getIncidentsByServiceId(String serviceId) {
        return incidentRepository.findByServiceIdOrderByCreatedAtDesc(serviceId);
    }

    public Incident addTimelineEvent(String incidentId, TimelineEvent event) {
        Incident incident = getIncidentById(incidentId);
        event.setTimestamp(LocalDateTime.now());
        incident.getTimeline().add(event);

        // Update incident status based on the action
        if ("INVESTIGATING".equalsIgnoreCase(event.getAction())) {
            incident.setStatus(IncidentStatus.INVESTIGATING);
        } else if ("IDENTIFIED".equalsIgnoreCase(event.getAction())) {
            incident.setStatus(IncidentStatus.IDENTIFIED);
        } else if ("MONITORING".equalsIgnoreCase(event.getAction())) {
            incident.setStatus(IncidentStatus.MONITORING);
        }

        return incidentRepository.save(incident);
    }

    public Incident resolveIncident(String id) {
        Incident incident = getIncidentById(id);
        incident.setStatus(IncidentStatus.RESOLVED);
        incident.setResolvedAt(LocalDateTime.now());
        incident.setDurationMinutes(
                Duration.between(incident.getCreatedAt(), LocalDateTime.now()).toMinutes());
        incident.getTimeline().add(TimelineEvent.builder()
                .action("RESOLVED")
                .description("Incident resolved")
                .performedBy("System")
                .timestamp(LocalDateTime.now())
                .build());

        // Update corresponding service status back to UP
        serviceRepository.findById(incident.getServiceId()).ifPresent(service -> {
            service.setStatus(ServiceStatus.UP);
            service.setUpdatedAt(LocalDateTime.now());
            serviceRepository.save(service);
        });

        return incidentRepository.save(incident);
    }

    public void deleteIncident(String id) {
        Incident incident = getIncidentById(id);
        incidentRepository.delete(incident);
    }

    public long countActiveIncidents() {
        return incidentRepository.countByStatusNot(IncidentStatus.RESOLVED);
    }
}
