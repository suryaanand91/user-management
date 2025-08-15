package com.company.user.service;

import com.company.user.dto.UserProfileResponse;
import com.company.user.dto.UserRegistrationRequest;
import com.company.user.entity.User;
import com.company.user.exceptions.DuplicateEmailException;
import com.company.user.exceptions.DuplicateUsernameException;
import com.company.user.exceptions.ResourceNotFoundException;
import com.company.user.repository.UserRepository;
import com.company.user.util.MessageUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @InjectMocks
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private MessageUtil messageUtil;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerUser_successful() {
        // Constructor initialization
        UserRegistrationRequest request = new UserRegistrationRequest("john", "pass123", "john@example.com");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("pass123")).thenReturn("encodedPass");
        when(messageUtil.getMessage("msg.register.successful")).thenReturn("User registered successfully");

        String result = userService.registerUser(request);

        assertEquals("User registered successfully", result);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerUser_duplicateUsername() {
        UserRegistrationRequest request = new UserRegistrationRequest("john", "john@example.com","pass123");

        when(userRepository.existsByUsername("john")).thenReturn(true);
        when(messageUtil.getMessage("error.duplicate_username")).thenReturn("Username already exists");

        DuplicateUsernameException ex = assertThrows(DuplicateUsernameException.class, () -> userService.registerUser(request));
        assertEquals("Username already exists", ex.getMessage());
    }

    @Test
    void registerUser_duplicateEmail() {
        UserRegistrationRequest request = new UserRegistrationRequest("john", "john@example.com","pass123");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(true);
        when(messageUtil.getMessage("error.duplicate_email")).thenReturn("Email already exists");

        DuplicateEmailException ex = assertThrows(DuplicateEmailException.class, () -> userService.registerUser(request));
        assertEquals("Email already exists", ex.getMessage());
    }

    @Test
    void getProfile_successful() {
        User user = new User();
        user.setUsername("john");
        user.setEmail("john@example.com");

        when(userRepository.findByUsername("john")).thenReturn(Optional.of(user));

        UserProfileResponse profile = userService.getProfile("john");

        assertEquals("john", profile.getUsername());
        assertEquals("john@example.com", profile.getEmail());
    }

    @Test
    void getProfile_userNotFound() {
        when(userRepository.findByUsername("unknown")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.getProfile("unknown"));
    }
}
