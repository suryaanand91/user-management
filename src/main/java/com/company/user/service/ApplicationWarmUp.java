package com.company.user.service;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.company.user.controller.HealthController;

import lombok.AllArgsConstructor;

import javax.sql.DataSource;
import java.sql.Connection;

@Component
@AllArgsConstructor
public class ApplicationWarmUp implements ApplicationRunner {

    private final AuthenticationManager authenticationManager;
    private final DataSource dataSource;

    @Override
    public void run(ApplicationArguments args) {
        try (Connection conn = dataSource.getConnection()) {
            System.out.println("DB connection warmed up.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken("dummy", "dummy")
            );
        } catch (Exception ignored) {
            System.out.println("AuthManager warmed up.");
        }
        try {
            RestTemplate restTemplate = new RestTemplate();
            String healthUrl = "http://localhost:8080/health";
            String response = restTemplate.getForObject(healthUrl, String.class);
            System.out.println("Health check response: " + response);
        } catch (Exception e) {
            System.err.println("Health check failed: " + e.getMessage());
        }
    }
}
