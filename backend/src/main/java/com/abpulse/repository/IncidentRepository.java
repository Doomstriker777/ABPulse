package com.abpulse.repository;

import com.abpulse.model.Incident;
import com.abpulse.model.IncidentStatus;
import com.abpulse.model.Severity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface IncidentRepository extends MongoRepository<Incident, String> {

    List<Incident> findByStatusNotOrderByCreatedAtDesc(IncidentStatus status);

    List<Incident> findByStatusOrderByCreatedAtDesc(IncidentStatus status);

    List<Incident> findByServiceIdOrderByCreatedAtDesc(String serviceId);

    List<Incident> findBySeverityOrderByCreatedAtDesc(Severity severity);

    List<Incident> findByStatusInOrderByCreatedAtDesc(List<IncidentStatus> statuses);

    long countByStatus(IncidentStatus status);

    long countBySeverity(Severity severity);

    long countByStatusNot(IncidentStatus status);

    List<Incident> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
