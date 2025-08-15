package com.company.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.user.entity.UserSession;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findBySessionToken(String sessionToken);
    void deleteBySessionToken(String sessionToken);
    Optional<UserSession> findBySessionTokenAndActiveTrue(String token);
}
