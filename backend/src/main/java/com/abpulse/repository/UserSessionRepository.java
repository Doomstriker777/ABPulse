package com.abpulse.repository;

import com.abpulse.model.UserSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserSessionRepository extends MongoRepository<UserSession, String> {

    Optional<UserSession> findByToken(String token);

    void deleteByToken(String token);

    void deleteByUserId(String userId);
}
