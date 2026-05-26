package com.abpulse.controller;

import com.abpulse.dto.ApiResponse;
import com.abpulse.model.AlertRule;
import com.abpulse.service.AlertService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for alert rule management.
 */
@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
public class AlertController {

    private final AlertService alertService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<AlertRule>>> getAllAlerts() {
        return ResponseEntity.ok(ApiResponse.success(alertService.getAllAlerts()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertRule>> getAlertById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(alertService.getAlertById(id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AlertRule>> createAlert(@Valid @RequestBody AlertRule alert) {
        AlertRule created = alertService.createAlert(alert);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertRule>> updateAlert(
            @PathVariable String id, @Valid @RequestBody AlertRule alert) {
        return ResponseEntity.ok(ApiResponse.success(alertService.updateAlert(id, alert)));
    }

    @PutMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<AlertRule>> toggleAlert(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(alertService.toggleAlert(id)));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse<List<AlertRule>>> getActiveAlerts() {
        return ResponseEntity.ok(ApiResponse.success(alertService.getActiveAlerts()));
    }

    @GetMapping("/triggered")
    public ResponseEntity<ApiResponse<List<AlertRule>>> getTriggeredAlerts() {
        return ResponseEntity.ok(ApiResponse.success(alertService.getTriggeredAlerts()));
    }

    @GetMapping("/service/{serviceId}")
    public ResponseEntity<ApiResponse<List<AlertRule>>> getByServiceId(@PathVariable String serviceId) {
        return ResponseEntity.ok(ApiResponse.success(alertService.getAlertsByServiceId(serviceId)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAlert(@PathVariable String id) {
        alertService.deleteAlert(id);
        return ResponseEntity.ok(ApiResponse.success("Alert deleted", null));
    }
}
