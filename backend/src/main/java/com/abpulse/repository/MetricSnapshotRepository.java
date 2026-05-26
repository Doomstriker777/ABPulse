package com.abpulse.repository;

import com.abpulse.model.MetricSnapshot;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MetricSnapshotRepository extends MongoRepository<MetricSnapshot, String> {

    List<MetricSnapshot> findByServiceIdAndTimestampBetweenOrderByTimestampAsc(
            String serviceId, LocalDateTime start, LocalDateTime end);

    List<MetricSnapshot> findByTimestampBetweenOrderByTimestampAsc(
            LocalDateTime start, LocalDateTime end);

    MetricSnapshot findFirstByServiceIdOrderByTimestampDesc(String serviceId);

    void deleteByServiceId(String serviceId);
}
