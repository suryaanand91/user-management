package com.company.user.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.company.user.exceptions.DuplicateEmailException;
import com.company.user.exceptions.DuplicateUsernameException;
import com.company.user.exceptions.ResourceNotFoundException;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.BadCredentialsException;

@RestController
@RequestMapping("/test")
public class TestExceptionController {

    @GetMapping("/duplicate-username")
    public void duplicateUsername() {
        throw new DuplicateUsernameException("Username already exists");
    }

    @GetMapping("/duplicate-email")
    public void duplicateEmail() {
        throw new DuplicateEmailException("Email already exists");
    }

    @GetMapping("/bad-credentials")
    public void badCredentials() {
        throw new BadCredentialsException("Invalid username or password");
    }

    @GetMapping("/not-found")
    public void notFound() {
        throw new ResourceNotFoundException("User not found");
    }

    @GetMapping("/db-error")
    public void dbError() {
        throw new DataAccessException("Database connection error") {};
    }

    @GetMapping("/other-error")
    public void otherError() {
        throw new RuntimeException("Something went wrong");
    }
}
