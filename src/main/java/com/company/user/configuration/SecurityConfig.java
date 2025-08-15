package com.company.user.configuration;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final SessionAuthFilter sessionAuthFilter;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable()) // disable CSRF for simplicity
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/health").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/user/register", "/api/user/login").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(sessionAuthFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
                .headers(headers -> headers.frameOptions().disable()) // allow H2 console
                .build();
    }
}


//package com.company.user.configuration;
//
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.http.HttpMethod;
//import org.springframework.security.config.annotation.web.builders.HttpSecurity;
//import org.springframework.security.web.SecurityFilterChain;
//
//
//import lombok.RequiredArgsConstructor;
//
//
//
//@Configuration
//@RequiredArgsConstructor
//public class SecurityConfig {
//	
//	 private final SessionAuthFilter sessionAuthFilter;
//
//	 
//	 @Bean
//	    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//	        return http
//	                .csrf(csrf -> csrf.disable()) // disable for testing or handle with cookies
//	                .authorizeHttpRequests(auth -> auth
//	                		.requestMatchers("/health").permitAll()
//	                		 .requestMatchers(HttpMethod.POST, "/api/user/register", "/api/user/login").permitAll()
//	                         .requestMatchers("/h2-console/**").permitAll()
//	                        .anyRequest().authenticated()
//	                )
//	                .addFilterBefore(sessionAuthFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
//	                .headers(headers -> headers.frameOptions().disable()) // for H2 console
//	                .build();
//	    }
//	}
