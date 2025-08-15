package com.company.user.configuration;

import com.company.user.service.UserSessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.io.IOException;
import java.util.Collections;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class SessionAuthFilterTest {

    @Mock
    private UserSessionService userSessionService;

    @Mock
    private FilterChain filterChain;

    @Mock
    private HttpServletRequest request;

    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private SessionAuthFilter filter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        // Clear security context before each test to avoid leakage
        SecurityContextHolder.clearContext();
    }

    @Test
    void doFilter_WithValidSessionToken_ShouldAuthenticateUser() throws ServletException, IOException {
        Cookie[] cookies = { new Cookie("SESSION_TOKEN", "valid-token") };
        when(request.getCookies()).thenReturn(cookies);
        when(userSessionService.validateSession("valid-token")).thenReturn(true);
        when(userSessionService.getUsernameFromToken("valid-token")).thenReturn("maria");

        filter.doFilter(request, response, filterChain);

        verify(userSessionService).validateSession("valid-token");
        verify(userSessionService).getUsernameFromToken("valid-token");
        verify(filterChain).doFilter(request, response);

        assertThat(SecurityContextHolder.getContext().getAuthentication())
                .isInstanceOf(UsernamePasswordAuthenticationToken.class);
        assertThat(SecurityContextHolder.getContext().getAuthentication().getName())
                .isEqualTo("maria");
    }

    @Test
    void doFilter_WithInvalidSessionToken_ShouldNotAuthenticateUser() throws ServletException, IOException {
        Cookie[] cookies = { new Cookie("SESSION_TOKEN", "invalid-token") };
        when(request.getCookies()).thenReturn(cookies);
        when(userSessionService.validateSession("invalid-token")).thenReturn(false);

        filter.doFilter(request, response, filterChain);

        verify(userSessionService).validateSession("invalid-token");
        verify(userSessionService, never()).getUsernameFromToken(any());
        verify(filterChain).doFilter(request, response);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void doFilter_NoCookies_ShouldNotAuthenticateUser() throws ServletException, IOException {
        when(request.getCookies()).thenReturn(null);

        filter.doFilter(request, response, filterChain);

        verify(userSessionService, never()).validateSession(any());
        verify(filterChain).doFilter(request, response);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }
}
