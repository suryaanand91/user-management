package com.company.user.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    private AuthenticationManager authenticationManager;
    private UserSessionService sessionService;
    private AuthService authService;

    @BeforeEach
    void setUp() {
        authenticationManager = mock(AuthenticationManager.class);
        sessionService = mock(UserSessionService.class);
        authService = new AuthService(authenticationManager, sessionService);
    }

    @Test
    void authenticateAndCreateSession_ShouldReturnSessionToken_WhenAuthSuccessful() {
        // Arrange
        String username = "maria";
        String password = "StrongPass123";
        String expectedToken = "session-token-123";

        Authentication mockAuth = mock(Authentication.class);

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenReturn(mockAuth);
        when(sessionService.createSession(username)).thenReturn(expectedToken);

        // Act
        String token = authService.authenticateAndCreateSession(username, password);

        // Assert
        assertThat(token).isEqualTo(expectedToken);

        // Verify authenticationManager is called with correct UsernamePasswordAuthenticationToken
        ArgumentCaptor<Authentication> authCaptor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager, times(1)).authenticate(authCaptor.capture());

        Authentication capturedAuth = authCaptor.getValue();
        assertThat(capturedAuth).isInstanceOf(UsernamePasswordAuthenticationToken.class);
        assertThat(capturedAuth.getName()).isEqualTo(username);
        assertThat(capturedAuth.getCredentials()).isEqualTo(password);

        // Verify session creation
        verify(sessionService, times(1)).createSession(username);
    }

    @Test
    void authenticateAndCreateSession_ShouldThrowException_WhenAuthFails() {
        // Arrange
        String username = "maria";
        String password = "WrongPass";

        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new RuntimeException("Bad credentials"));

        // Act + Assert
        try {
            authService.authenticateAndCreateSession(username, password);
        } catch (RuntimeException ex) {
            assertThat(ex).hasMessageContaining("Bad credentials");
        }

        verify(sessionService, never()).createSession(any());
    }
}
