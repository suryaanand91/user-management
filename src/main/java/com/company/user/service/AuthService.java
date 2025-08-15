
/**
 * Service for authentication and session management.
 * Provides methods to authenticate users, create sessions, and fetch the currently logged-in user.
 */
package com.company.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.company.user.exceptions.UnauthorizedException;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {
	
		private final AuthenticationManager authenticationManager;
		private final UserSessionService sessionService;

	   
		/**
	     * Authenticates a user with the provided username and password, 
	     * and creates a session token.
	     *
	     * @param username the username
	     * @param password the password
	     * @return the generated session token
	     */
		
	    public String authenticateAndCreateSession(String username, String password) {

	    	log.info("Attempting authentication for username: {}", username);
	        Authentication auth = authenticationManager.authenticate(
	                new UsernamePasswordAuthenticationToken(username, password)
	        );
	        log.info("Authentication successful for username: {}", username);

	       // SecurityContextHolder.getContext().setAuthentication(auth);

	        String token = sessionService.createSession(username);
	        log.debug("Session token created for username {}: {}", username, token);

	        return token;
	    }
	    
	    
	    /**
	     * Retrieves the username of the currently authenticated user.
	     *
	     * @return the current username
	     */
	    public String getCurrentUsername() {
	    	 String username = SecurityContextHolder.getContext().getAuthentication().getName();
	    	 log.debug("Retrieved current authenticated username: {}", username);
	 		return username; 
	    }
	
}
	
