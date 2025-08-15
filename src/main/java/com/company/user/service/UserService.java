/**
 * Service class for user-related operations such as registration, fetching profiles,
 * and cache management.
 */

package com.company.user.service;


import org.springframework.stereotype.Service;

import com.company.user.dto.UserProfileResponse;
import com.company.user.dto.UserRegistrationRequest;
import com.company.user.entity.User;
import com.company.user.repository.UserRepository;
import com.company.user.util.MessageUtil;
import com.company.user.exceptions.DuplicateEmailException;
import com.company.user.exceptions.DuplicateUsernameException;
import com.company.user.exceptions.ResourceNotFoundException;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;


@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final MessageUtil messageUtil;
    
    
    /**
     * Registers a new user in the system.
     *
     * @param request the registration request containing username, password, and email
     * @return success message
     */
    public String registerUser(UserRegistrationRequest request) {

        log.info("Attempting to register user: {}", request.getUsername());

        // Check duplicate user name
        if (userRepository.existsByUsername(request.getUsername())) {
            log.warn("Duplicate username attempt: {}", request.getUsername());
            throw new DuplicateUsernameException(messageUtil.getMessage("error.duplicate_username"));
        }
        // Check duplicate email Id
        if (userRepository.existsByEmail(request.getEmail())) {
        	log.warn("Duplicate email attempt: {}", request.getUsername());
            throw new DuplicateEmailException(messageUtil.getMessage("error.duplicate_email"));
        }

        
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());       
        
        
        try {
            userRepository.save(user);
            log.info("User '{}' registered successfully", user.getUsername());
        } catch (Exception e) {
            log.error("Database error occurred: {}", e.getMessage());
            throw new RuntimeException(messageUtil.getMessage("error.db"));
        }
        log.info("User '{}' registered successfully", user.getUsername());

        return messageUtil.getMessage("msg.register.successful");
    }
    
    
    /**
     * Fetches a user profile by username.
     * The result is cached using Spring Cache.
     *
     * @param username the username
     * @return UserProfileResponse with username and email
     * @throws ResourceNotFoundException if user not found
     */
    @Cacheable(value = "userProfiles", key = "#username")
    public UserProfileResponse getProfile(String username) {

        log.debug("Fetching profile for user: {}", username);
        return userRepository.findByUsername(username)
                .map(u -> new UserProfileResponse(u.getUsername(), u.getEmail()))
                .orElseThrow(() -> {
                    log.warn("User profile not found: {}", username);
                    return new ResourceNotFoundException("User not found");
                });
    }
    /**
     * Evicts cached user profile by username.
     *
     * @param username the username whose profile cache should be cleared
     */
    @CacheEvict(value = "userProfiles", key = "#username")
    public void evictProfileCache(String username) {
        log.info("Evicted cache for user: {}", username);
    }
}