package com.abpulse.service;

import com.abpulse.exception.ResourceNotFoundException;
import com.abpulse.model.AlertRule;
import com.abpulse.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Business logic for alert rule management.
 * Handles CRUD operations, toggling, and trigger tracking.
 */
@org.springframework.stereotype.Service
@RequiredArgsConstructor
public class AlertService {

    private final AlertRuleRepository alertRuleRepository;

    public List<AlertRule> getAllAlerts() {
        return alertRuleRepository.findAll();
    }

    public AlertRule getAlertById(String id) {
        return alertRuleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AlertRule", "id", id));
    }

    public AlertRule createAlert(AlertRule alert) {
        alert.setCreatedAt(LocalDateTime.now());
        alert.setActive(true);
        return alertRuleRepository.save(alert);
    }

    public AlertRule updateAlert(String id, AlertRule alertDetails) {
        AlertRule alert = getAlertById(id);
        alert.setName(alertDetails.getName());
        alert.setMetric(alertDetails.getMetric());
        alert.setCondition(alertDetails.getCondition());
        alert.setThreshold(alertDetails.getThreshold());
        alert.setChannels(alertDetails.getChannels());
        return alertRuleRepository.save(alert);
    }

    public AlertRule toggleAlert(String id) {
        AlertRule alert = getAlertById(id);
        alert.setActive(!alert.isActive());
        return alertRuleRepository.save(alert);
    }

    public List<AlertRule> getActiveAlerts() {
        return alertRuleRepository.findByActive(true);
    }

    public List<AlertRule> getTriggeredAlerts() {
        return alertRuleRepository.findByLastTriggeredAtNotNullOrderByLastTriggeredAtDesc();
    }

    public List<AlertRule> getAlertsByServiceId(String serviceId) {
        return alertRuleRepository.findByServiceId(serviceId);
    }

    public void deleteAlert(String id) {
        AlertRule alert = getAlertById(id);
        alertRuleRepository.delete(alert);
    }
}
