package com.src.main.util;

import org.springframework.stereotype.Component;

@Component
public final class TokenUtils {

    private TokenUtils() {
    }

    public String extractToken(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        return authHeader.substring(7);
    }
}
