package com.abpulse.repository;

import com.abpulse.model.Service;
import com.abpulse.model.ServiceStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ServiceRepository extends MongoRepository<Service, String> {

    List<Service> findByStatus(ServiceStatus status);

    List<Service> findByEnvironment(String environment);

    List<Service> findByTeamId(String teamId);

    @Query("{'name': {$regex: ?0, $options: 'i'}}")
    List<Service> searchByName(String query);

    @Query("{'tags': {$in: ?0}}")
    List<Service> findByTagsIn(List<String> tags);

    long countByStatus(ServiceStatus status);

    List<Service> findByStatusIn(List<ServiceStatus> statuses);
}
