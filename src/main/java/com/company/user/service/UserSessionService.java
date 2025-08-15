package com.company.user.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.company.user.entity.UserSession;
import com.company.user.repository.UserSessionRepository;

@Service
public class UserSessionService {

    private final UserSessionRepository sessionRepo;

    @Value("${security.session.ttl-minutes}")
    private long sessionDurationMinutes;

    public UserSessionService(UserSessionRepository sessionRepo) {
        this.sessionRepo = sessionRepo;
    }

    public String createSession(String username) {
        String token = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        UserSession session = new UserSession();
        session.setUsername(username);
        session.setSessionToken(token);
        session.setCreatedAt(now);
        session.setExpiresAt(now.plus(Duration.ofMinutes(sessionDurationMinutes)));
        session.setActive(true);

        sessionRepo.save(session);
        return token;
    }

    public boolean validateSession(String token) {
    	return sessionRepo.findBySessionTokenAndActiveTrue(token)
                .filter(s -> s.getExpiresAt().isAfter(LocalDateTime.now()))
                .isPresent();
        }
       
    public String getUsernameFromToken(String token) {
        return sessionRepo.findBySessionTokenAndActiveTrue(token)
                .filter(s -> s.getExpiresAt().isAfter(LocalDateTime.now()))
                .map(UserSession::getUsername)
                .orElse(null);
    }

    public void invalidateToken(String token) {
    	sessionRepo.findBySessionToken(token).ifPresent(s -> {
            s.setActive(false);
            sessionRepo.save(s);
        });
    }
}
