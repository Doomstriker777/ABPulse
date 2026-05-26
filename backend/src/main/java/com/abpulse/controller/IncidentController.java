package com.abpulse.controller;

import com.abpulse.dto.ApiResponse;
import com.abpulse.model.Incident;
import com.abpulse.model.TimelineEvent;
import com.abpulse.service.IncidentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for incident lifecycle management.
 */
@RestController
@RequestMapping("/api/v1/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Incident>>> getAllIncidents() {
        return ResponseEntity.ok(ApiResponse.success(incidentService.getAllIncidents()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Incident>> getIncidentById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(incidentService.getIncidentById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Incident>> createIncident(@Valid @RequestBody Incident incident) {
        Incident created = incidentService.createIncident(incident);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<Incident>>> getActiveIncidents() {
        return ResponseEntity.ok(ApiResponse.success(incidentService.getActiveIncidents()));
    }

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<ApiResponse<List<Incident>>> getByServiceId(@PathVariable String serviceId) {
        return ResponseEntity.ok(ApiResponse.success(incidentService.getIncidentsByServiceId(serviceId)));
    }

    @PostMapping("/{id}/timeline")
    public ResponseEntity<ApiResponse<Incident>> addTimelineEvent(
            @PathVariable String id, @RequestBody TimelineEvent event) {
        return ResponseEntity.ok(ApiResponse.success(incidentService.addTimelineEvent(id, event)));
    }

    @PutMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<Incident>> resolveIncident(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success("Incident resolved", incidentService.resolveIncident(id)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteIncident(@PathVariable String id) {
        incidentService.deleteIncident(id);
        return ResponseEntity.ok(ApiResponse.success("Incident deleted", null));
    }
}
