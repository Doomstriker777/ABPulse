package com.abpulse.repository;

import com.abpulse.model.AlertRule;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AlertRuleRepository extends MongoRepository<AlertRule, String> {

    List<AlertRule> findByServiceId(String serviceId);

    List<AlertRule> findByActive(boolean active);

    List<AlertRule> findByLastTriggeredAtNotNullOrderByLastTriggeredAtDesc();

    long countByActive(boolean active);
}
