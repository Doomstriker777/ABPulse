package com.abpulse.repository;

import com.abpulse.model.HealthCheck;
import com.abpulse.model.ServiceStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HealthCheckRepository extends MongoRepository<HealthCheck, String> {

    List<HealthCheck> findByServiceIdOrderByCheckedAtDesc(String serviceId, Pageable pageable);

    List<HealthCheck> findByServiceIdAndCheckedAtBetweenOrderByCheckedAtAsc(
            String serviceId, LocalDateTime start, LocalDateTime end);

    Optional<HealthCheck> findFirstByServiceIdOrderByCheckedAtDesc(String serviceId);

    List<HealthCheck> findByCheckedAtBetween(LocalDateTime start, LocalDateTime end);

    long countByServiceIdAndStatus(String serviceId, ServiceStatus status);

    long countByServiceId(String serviceId);

    void deleteByServiceId(String serviceId);
}
