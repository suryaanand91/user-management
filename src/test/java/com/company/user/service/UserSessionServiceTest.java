package com.company.user.service;

import com.company.user.entity.UserSession;
import com.company.user.repository.UserSessionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserSessionServiceTest {

    private UserSessionRepository sessionRepo;
    private UserSessionService sessionService;

    @BeforeEach
    void setUp() {
        sessionRepo = mock(UserSessionRepository.class);
        sessionService = new UserSessionService(sessionRepo);
    }

    @Test
    void createSession_ShouldSaveAndReturnToken() {
        // Act
        String token = sessionService.createSession("maria");

        // Assert token format
        assertThat(token).isNotNull();
        assertThat(UUID.fromString(token)).isInstanceOf(UUID.class);

        // Verify save was called
        ArgumentCaptor<UserSession> captor = ArgumentCaptor.forClass(UserSession.class);
        verify(sessionRepo, times(1)).save(captor.capture());

        UserSession savedSession = captor.getValue();
        assertThat(savedSession.getUsername()).isEqualTo("maria");
        assertThat(savedSession.getSessionToken()).isEqualTo(token);
        assertThat(savedSession.isActive()).isTrue();
    }

    @Test
    void validateSession_ShouldReturnTrue_WhenTokenActiveAndNotExpired() {
        UserSession session = new UserSession();
        session.setSessionToken("abc");
        session.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        session.setActive(true);

        when(sessionRepo.findBySessionTokenAndActiveTrue("abc"))
                .thenReturn(Optional.of(session));

        boolean result = sessionService.validateSession("abc");
        assertThat(result).isTrue();
    }

    @Test
    void validateSession_ShouldReturnFalse_WhenExpired() {
        UserSession session = new UserSession();
        session.setSessionToken("abc");
        session.setExpiresAt(LocalDateTime.now().minusMinutes(1));
        session.setActive(true);

        when(sessionRepo.findBySessionTokenAndActiveTrue("abc"))
                .thenReturn(Optional.of(session));

        boolean result = sessionService.validateSession("abc");
        assertThat(result).isFalse();
    }

    @Test
    void getUsernameFromToken_ShouldReturnUsername_WhenValid() {
        UserSession session = new UserSession();
        session.setUsername("maria");
        session.setExpiresAt(LocalDateTime.now().plusMinutes(10));
        session.setActive(true);

        when(sessionRepo.findBySessionTokenAndActiveTrue("abc"))
                .thenReturn(Optional.of(session));

        String username = sessionService.getUsernameFromToken("abc");
        assertThat(username).isEqualTo("maria");
    }

    @Test
    void getUsernameFromToken_ShouldReturnNull_WhenInvalid() {
        when(sessionRepo.findBySessionTokenAndActiveTrue("invalid"))
                .thenReturn(Optional.empty());

        String username = sessionService.getUsernameFromToken("invalid");
        assertThat(username).isNull();
    }

    @Test
    void invalidateToken_ShouldSetActiveFalse_WhenTokenExists() {
        UserSession session = new UserSession();
        session.setSessionToken("abc");
        session.setActive(true);

        when(sessionRepo.findBySessionToken("abc"))
                .thenReturn(Optional.of(session));

        sessionService.invalidateToken("abc");

        assertThat(session.isActive()).isFalse();
        verify(sessionRepo, times(1)).save(session);
    }

    @Test
    void invalidateToken_ShouldDoNothing_WhenTokenNotFound() {
        when(sessionRepo.findBySessionToken("missing"))
                .thenReturn(Optional.empty());

        sessionService.invalidateToken("missing");

        verify(sessionRepo, never()).save(any());
    }
}
