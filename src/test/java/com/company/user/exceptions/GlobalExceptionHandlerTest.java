package com.company.user.exceptions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import com.company.user.controller.TestExceptionController;
import com.company.user.service.UserSessionService;

@WebMvcTest(controllers = TestExceptionController.class)
@Import(GlobalExceptionHandler.class)
@AutoConfigureMockMvc(addFilters = false)
class GlobalExceptionHandlerTest {

   

    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private UserSessionService userSessionService;

    @Test
    void whenDuplicateUsername_thenReturns409() throws Exception {
        mockMvc.perform(get("/test/duplicate-username"))
               .andExpect(status().isConflict())
               .andExpect(jsonPath("$.message").value("Username already exists"));
    }

    @Test
    void whenDuplicateEmail_thenReturns409() throws Exception {
        mockMvc.perform(get("/test/duplicate-email"))
               .andExpect(status().isConflict())
               .andExpect(jsonPath("$.message").value("Email already exists"));
    }

    @Test
    void whenBadCredentials_thenReturns401() throws Exception {
        mockMvc.perform(get("/test/bad-credentials"))
               .andExpect(status().isUnauthorized())
               .andExpect(jsonPath("$.message").value("Invalid username or password"));
    }
    
    @Test
    void whenResourceNotFound_thenReturns404() throws Exception {
        mockMvc.perform(get("/test/not-found"))
               .andExpect(status().isNotFound())
               .andExpect(jsonPath("$.message").value("User not found"));
    }

    @Test
    void whenDataAccessException_thenReturns500() throws Exception {
        mockMvc.perform(get("/test/db-error"))
               .andExpect(status().isInternalServerError())
               .andExpect(jsonPath("$.message").value("Database connection error"));
    }

    @Test
    void whenGenericException_thenReturns500() throws Exception {
        mockMvc.perform(get("/test/other-error"))
               .andExpect(status().isInternalServerError())
               .andExpect(jsonPath("$.message").value("Something went wrong"));
    }
}