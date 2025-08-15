package com.company.user.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;

import jakarta.servlet.http.Cookie;

import static org.junit.jupiter.api.Assertions.*;

class CookieUtilTest {

    private CookieUtil cookieUtil;

    @BeforeEach
    void setUp() {
        cookieUtil = new CookieUtil();
        
        cookieUtil.setHttpOnly(true);
        cookieUtil.setSecure(true);
        cookieUtil.setMaxAge(3600);
        cookieUtil.setSessionTokenName("SESSION_TOKEN");
        cookieUtil.setPath("/");
        cookieUtil.setSameSite("Strict");
        cookieUtil.setMinAge(0);



    }

    @Test
    void testCreateSessionCookie() {
        String tokenValue = "abc123";
        Cookie cookie = cookieUtil.createSessionCookie(tokenValue);

        assertEquals("SESSION_TOKEN", cookie.getName());
        assertEquals(tokenValue, cookie.getValue());
        assertEquals("/", cookie.getPath());
        assertEquals(3600, cookie.getMaxAge());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.getSecure());
    }

    @Test
    void testClearSessionCookie() {
        ResponseCookie cookie = cookieUtil.clearSessionCookie();

        assertEquals("SESSION_TOKEN", cookie.getName());
        assertEquals("", cookie.getValue());
        assertEquals("/", cookie.getPath());
        assertEquals("Strict", cookie.getSameSite());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
    }
}
