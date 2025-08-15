package com.company.user.controller;

import com.company.user.dto.*;
import com.company.user.service.AuthService;
import com.company.user.service.UserService;
import com.company.user.service.UserSessionService;
import com.company.user.util.CookieUtil;
import com.company.user.util.MessageUtil;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserControllerTest {

    @Mock
    private UserService userService;
    @Mock
    private AuthService authService;
    @Mock
    private UserSessionService sessionService;
    @Mock
    private CookieUtil cookieUtil;
    @Mock
    private MessageUtil messageUtil;
    @Mock
    private HttpServletResponse response;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // -------- registerUser tests --------
    @Test
    void testRegisterUser_Success() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                "john123",
                "john@example.com",
                "Password123"
        );

        when(userService.registerUser(request)).thenReturn("User registered successfully");

        ResponseEntity<ApiResponse> responseEntity = userController.registerUser(request);

        assertEquals(200, responseEntity.getStatusCodeValue());
        assertEquals("User registered successfully", responseEntity.getBody().getMessage());
    }

    @Test
    void testRegisterUser_ServiceException() {
        UserRegistrationRequest request = new UserRegistrationRequest(
                "john123",
                "john@example.com",
                "Password123"
        );

        when(userService.registerUser(request)).thenThrow(new RuntimeException("DB error"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userController.registerUser(request));
        assertEquals("DB error", exception.getMessage());
    }

    // -------- login tests --------
    @Test
    void testLogin_Success() {
        LoginRequest request = new LoginRequest();
        request.setUsername("john123");
        request.setPassword("Password123");

        String token = "token123";
        Cookie cookie = new Cookie("SESSION_TOKEN", token);

        when(authService.authenticateAndCreateSession("john123", "Password123")).thenReturn(token);
        when(cookieUtil.createSessionCookie(token)).thenReturn(cookie);
        when(messageUtil.getMessage("msg.login.successful")).thenReturn("Login successful");

        ResponseEntity<ApiResponse> responseEntity = userController.login(request, response);

        verify(response).addCookie(cookie);
        assertEquals(200, responseEntity.getStatusCodeValue());
        assertEquals("Login successful", responseEntity.getBody().getMessage());
    }

    @Test
    void testLogin_AuthenticationFailure() {
        LoginRequest request = new LoginRequest();
        request.setUsername("john123");
        request.setPassword("wrongpass");

        when(authService.authenticateAndCreateSession("john123", "wrongpass"))
                .thenThrow(new RuntimeException("Invalid credentials"));

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> userController.login(request, response));
        assertEquals("Invalid credentials", exception.getMessage());
    }

    // -------- profile tests --------
    @Test
    void testProfile_Success() {
        String username = "john123";
        UserProfileResponse profile = new UserProfileResponse("john123",
                "john@example.com");
        profile.setUsername(username);

        when(authService.getCurrentUsername()).thenReturn(username);
        when(userService.getProfile(username)).thenReturn(profile);

        ResponseEntity<UserProfileResponse> responseEntity = userController.profile();

        assertEquals(200, responseEntity.getStatusCodeValue());
        assertEquals(username, responseEntity.getBody().getUsername());
    }

    

    // -------- logout tests --------
    @Test
    void testLogout_WithToken() {
        String token = "token123";
        ResponseCookie cleared = ResponseCookie.from("SESSION_TOKEN", "")
                .path("/")
                .build();

        when(cookieUtil.clearSessionCookie()).thenReturn(cleared);
        when(messageUtil.getMessage("msg.logout")).thenReturn("Logged out");

        ResponseEntity<ApiResponse> responseEntity = userController.logout(token, response);

        verify(sessionService).invalidateToken(token);
        verify(response).addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
        assertEquals("Logged out", responseEntity.getBody().getMessage());
    }

    @Test
    void testLogout_NoToken() {
        ResponseCookie cleared = ResponseCookie.from("SESSION_TOKEN", "")
                .path("/")
                .build();
        when(cookieUtil.clearSessionCookie()).thenReturn(cleared);
        when(messageUtil.getMessage("msg.logout")).thenReturn("Logged out");

        ResponseEntity<ApiResponse> responseEntity = userController.logout(null, response);

        verify(sessionService, never()).invalidateToken(any());
        verify(response).addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
        assertEquals("Logged out", responseEntity.getBody().getMessage());
    }
}
