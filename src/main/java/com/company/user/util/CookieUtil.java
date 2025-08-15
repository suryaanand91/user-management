package com.company.user.util;

import jakarta.servlet.http.Cookie;
import lombok.Setter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
@Setter
public class CookieUtil {

    @Value("${cookie.session.httpOnly}")
    private boolean httpOnly;

    @Value("${cookie.session.secure}")
    private boolean secure;

    @Value("${cookie.session.maxAge}")
    private int maxAge;
    
	@Value("${session.token.name}")
	private String sessionTokenName;
	
	@Value("${cookie.session.path:/}")
	private String path;

	@Value("${cookie.session.sameSite:Strict}")
	private String sameSite;

	@Value("${cookie.session.invalid.age}")
	private int minAge;

    public Cookie createSessionCookie( String value) {
        Cookie cookie = new Cookie(sessionTokenName, value);
        cookie.setHttpOnly(httpOnly);
        cookie.setSecure(secure);
        cookie.setPath(path);
        cookie.setMaxAge(maxAge);
        return cookie;
    }
    
    public ResponseCookie clearSessionCookie() {
        return ResponseCookie.from(sessionTokenName, "")
                .httpOnly(httpOnly)
                .secure(secure)
                .path(path)
                .sameSite(sameSite)
                .maxAge(minAge)
                .build();
    }
}


//package com.company.user.util;
//
//import jakarta.servlet.http.Cookie;
//import org.springframework.http.ResponseCookie;
//import org.springframework.stereotype.Component;
//
//import java.time.Duration;
//
//@Component
//public class CookieUtil {
//
//  public Cookie createSessionCookie(String token) {
//      Cookie cookie = new Cookie("SESSION_TOKEN", token);
//      cookie.setPath("/");
//      cookie.setHttpOnly(true);
//      cookie.setMaxAge((int) Duration.ofHours(1).getSeconds()); // 1 hour session
//      return cookie;
//  }
//
//  public ResponseCookie clearSessionCookie() {
//      return ResponseCookie.from("SESSION_TOKEN", "")
//              .path("/")
//              .httpOnly(true)
//              .maxAge(0)
//              .build();
//  }
//}

