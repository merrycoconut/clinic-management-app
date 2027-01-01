package com.src.main.controller;

import java.time.Duration;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.util.TokenUtils;

@RestController
public class AuthController {

    private final TokenUtils tokenUtils;

    public AuthController(TokenUtils tokenUtils) {
        this.tokenUtils = tokenUtils;
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> adminLogout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, tokenUtils.tokenCookie("", Duration.ZERO))
                .build();
    }
}
