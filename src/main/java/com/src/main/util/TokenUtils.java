package com.src.main.util;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

@Component
public final class TokenUtils {
    @Value("${app.cookie.secure:true}")
    private boolean secureCookie;

    private TokenUtils() {
    }

    public String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.substring(7);
    }

    public String tokenCookie(String token, Duration maxAge) {
        return ResponseCookie.from("token", token)
                .httpOnly(true) // JavaScript can't read it
                .secure(secureCookie)
                .sameSite("Strict") // other sites can't trigger it
                .path("/") // only sent to this page
                .maxAge(maxAge) // 7 days, same as the token
                .build()
                .toString();
    }
}
