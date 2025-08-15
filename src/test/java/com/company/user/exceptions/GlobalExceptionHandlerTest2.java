package com.company.user.exceptions;


import com.company.user.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest2 {

    private GlobalExceptionHandler exceptionHandler;

    @Mock
    private MethodArgumentNotValidException ex;

    @Mock
    private BindingResult bindingResult;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        ex = mock(MethodArgumentNotValidException.class);
        bindingResult = mock(BindingResult.class);
    }

    @Test
    void testHandleValidationExceptions_EmailError() {
        FieldError emailError = new FieldError("user", "email", "Invalid email");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(emailError));

        ResponseEntity<ApiResponse> response = exceptionHandler.handleValidationExceptions(ex);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Invalid email", response.getBody().getMessage());
    }

    @Test
    void testHandleValidationExceptions_PasswordError() {
        FieldError passwordError = new FieldError("user", "password", "Password too short");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(passwordError));

        ResponseEntity<ApiResponse> response = exceptionHandler.handleValidationExceptions(ex);

        assertEquals(400, response.getStatusCodeValue());
        assertEquals("Password too short", response.getBody().getMessage());
    }

    @Test
    void testHandleValidationExceptions_MultipleErrors() {
        FieldError emailError = new FieldError("user", "email", "Invalid email");
        FieldError passwordError = new FieldError("user", "password", "Password too short");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(
                java.util.Arrays.asList(emailError, passwordError)
        );

        ResponseEntity<ApiResponse> response = exceptionHandler.handleValidationExceptions(ex);

        assertEquals(422, response.getStatusCodeValue());
        assertTrue(response.getBody().getMessage().contains("Invalid email"));
        assertTrue(response.getBody().getMessage().contains("Password too short"));
    }
}
