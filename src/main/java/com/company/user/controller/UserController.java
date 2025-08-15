/**
 * REST controller for user-related operations such as registration, login, logout,
 * and fetching user profile. Handles HTTP requests at '/api/user'.
 */

package com.company.user.controller;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import com.company.user.dto.*;
import com.company.user.service.AuthService;
import com.company.user.service.UserService;
import com.company.user.service.UserSessionService;
import com.company.user.util.CookieUtil;
import com.company.user.util.MessageUtil;

@RestController
@RequestMapping("/api/user")
@AllArgsConstructor
@Slf4j
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    private final UserSessionService sessionService;
    private final CookieUtil cookieUtil;
    private final MessageUtil messageUtil;

    /**
     * Registers a new user in the system.
     *
     * @param request the registration request containing username, email, and password.
     * @return a ResponseEntity with an ApiResponse containing success message.
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@RequestBody @Validated UserRegistrationRequest request) {
    	log.info("Register request for username: {}", request.getUsername());
    	return ResponseEntity.ok(new ApiResponse(userService.registerUser(request)));
    }

    /**
     * Authenticates a user and creates a session cookie.
     *
     * @param request  the login request containing username and password.
     * @param response the HttpServletResponse to add the session cookie.
     * @return a ResponseEntity with an ApiResponse containing login success message.
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse> login(@RequestBody LoginRequest request,
                                             HttpServletResponse response) {
    	log.info("Login attempt for username: {}", request.getUsername());
        String token = authService.authenticateAndCreateSession(request.getUsername(), request.getPassword());

        Cookie cookie = cookieUtil.createSessionCookie(token);
        response.addCookie(cookie);
        
        log.info("User '{}' logged in successfully, session cookie created.", request.getUsername());

        return ResponseEntity.ok(new ApiResponse(messageUtil.getMessage("msg.login.successful")));
    }

    /**
     * Fetches the currently logged-in user's profile.
     *
     * @return a ResponseEntity with UserProfileResponse containing username and email.
     */
    @GetMapping("/profile")
    public ResponseEntity<UserProfileResponse> profile() {
    	
        String username = authService.getCurrentUsername();

        log.info("Fetching profile for username: {}", username);
        
        return ResponseEntity.ok(userService.getProfile(username));
    }
    
    
    /**
     * Logs out the user by invalidating the session and clearing the session cookie.
     *
     * @param token    the session token from cookie (optional).
     * @param response the HttpServletResponse to clear the cookie.
     * @return a ResponseEntity with ApiResponse containing logout success message.
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse> logout(@CookieValue(name = "SESSION_TOKEN", required = false) String token,
                                              HttpServletResponse response) {
        if (token != null) {
        	log.info("Invalidating session for token: {}", token);
        	sessionService.invalidateToken(token);
        }
        else {
            log.warn("Logout called but no session token found.");
        }
        ResponseCookie cleared = cookieUtil.clearSessionCookie();
        response.addHeader(HttpHeaders.SET_COOKIE, cleared.toString());
        log.info("Session cookie cleared.");
        return ResponseEntity.ok(new ApiResponse(messageUtil.getMessage("msg.logout")));
    }
}
