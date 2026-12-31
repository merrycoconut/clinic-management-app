package com.src.main.controller;

import java.time.Duration;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.dto.LoginDTO;
import com.src.main.service.Service;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private Service service;

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> adminLogin(@Valid @RequestBody LoginDTO login) {

        ResponseEntity<Map<String, String>> res = service.validateAdmin(login);
        if (res.getStatusCode() != HttpStatus.OK) {
            return res;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, tokenCookie(res.getBody().get("res"), Duration.ofDays(7)))
                .body(res.getBody());
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> adminLogout() {
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, tokenCookie("", Duration.ZERO))
                .build();
    }

    private String tokenCookie(String token, Duration maxAge) {
        return ResponseCookie.from("adminToken", token)
                .httpOnly(true) // JavaScript can't read it
                .sameSite("Strict") // other sites can't trigger it
                .path("/dashboard/admin") // only sent to this page
                .maxAge(maxAge) // 7 days, same as the token
                .build()
                .toString();
    }
}
