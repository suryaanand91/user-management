
package com.company.user.configuration;

import jakarta.servlet.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import com.company.user.service.UserSessionService;

import java.io.IOException;
import java.util.List;

@Component
public class SessionAuthFilter implements Filter {

    private final UserSessionService sessionService;

    public SessionAuthFilter(UserSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        String token = null;

        if (request.getCookies() != null) {
            for (Cookie c : request.getCookies()) {
                if ("SESSION_TOKEN".equals(c.getName())) {
                    token = c.getValue();
                    break;
                }
            }
        }

        if (token != null && sessionService.validateSession(token)) {
            String username = sessionService.getUsernameFromToken(token);

            // Add USER role to avoid Spring Security blocking request
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(username, null, List.of(() -> "USER"));
            SecurityContextHolder.getContext().setAuthentication(auth);

        } 

        chain.doFilter(req, res);
    }
}

//package com.company.user.configuration;
//
//import jakarta.servlet.*;
//import jakarta.servlet.http.Cookie;
//import jakarta.servlet.http.HttpServletRequest;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Component;
//
//import com.company.user.service.AuthService;
//import com.company.user.service.UserSessionService;
//
//import java.io.IOException;
//import java.util.Collections;
//
//@Component
//public class SessionAuthFilter implements Filter {
//
//	@Value("${session.token.name}")
//	private String sessionTokenName;
//	
//    private final UserSessionService authService;
//
//    public SessionAuthFilter(UserSessionService authService) {
//        this.authService = authService;
//    }
//
//    @Override
//    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
//            throws IOException, ServletException {
//
//        HttpServletRequest request = (HttpServletRequest) req;
//        String token = null;
//
//        if (request.getCookies() != null) {
//            for (Cookie c : request.getCookies()) {
//                if (sessionTokenName.equals(c.getName())) {
//                    token = c.getValue();
//                    break;
//                }
//            }
//        }
//
//        if (token != null && authService.validateSession(token)) {
//            String username = authService.getUsernameFromToken(token);
//            UsernamePasswordAuthenticationToken auth =
//                    new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());
//            SecurityContextHolder.getContext().setAuthentication(auth);
//        }
//
//        chain.doFilter(req, res);
//    }
//}