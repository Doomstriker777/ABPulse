package com.abpulse.controller;

import com.abpulse.dto.ApiResponse;
import com.abpulse.dto.ServiceHealthSummary;
import com.abpulse.model.Service;
import com.abpulse.model.ServiceStatus;
import com.abpulse.service.ServiceMonitorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for managing monitored services.
 * Provides CRUD endpoints, search, filtering, and health map.
 */
@RestController
@RequestMapping("/api/v1/services")
@RequiredArgsConstructor
public class ServiceController {

    private final ServiceMonitorService serviceMonitorService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<Service>>> getAllServices() {
        return ResponseEntity.ok(ApiResponse.success(serviceMonitorService.getAllServices()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Service>> getServiceById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(serviceMonitorService.getServiceById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<Service>> createService(@Valid @RequestBody Service service) {
        Service created = serviceMonitorService.createService(service);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Service>> updateService(
            @PathVariable String id, @Valid @RequestBody Service service) {
        return ResponseEntity.ok(ApiResponse.success("Service updated", serviceMonitorService.updateService(id, service)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteService(@PathVariable String id) {
        serviceMonitorService.deleteService(id);
        return ResponseEntity.ok(ApiResponse.success("Service deleted", null));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<Service>>> searchServices(@RequestParam String query) {
        return ResponseEntity.ok(ApiResponse.success(serviceMonitorService.searchServices(query)));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse<List<Service>>> getByStatus(@PathVariable ServiceStatus status) {
        return ResponseEntity.ok(ApiResponse.success(serviceMonitorService.getServicesByStatus(status)));
    }

    @GetMapping("/environment/{environment}")
    public ResponseEntity<ApiResponse<List<Service>>> getByEnvironment(@PathVariable String environment) {
        return ResponseEntity.ok(ApiResponse.success(serviceMonitorService.getServicesByEnvironment(environment)));
    }

    @GetMapping("/health-map")
    public ResponseEntity<ApiResponse<List<ServiceHealthSummary>>> getHealthMap() {
        return ResponseEntity.ok(ApiResponse.success(serviceMonitorService.getServiceHealthMap()));
    }
}
