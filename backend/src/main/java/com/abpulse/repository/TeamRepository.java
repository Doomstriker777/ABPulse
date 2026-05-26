package com.abpulse.repository;

import com.abpulse.model.Team;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends MongoRepository<Team, String> {

    List<Team> findByDepartment(String department);

    List<Team> findByNameContainingIgnoreCase(String name);
}
