package com.src.main.controller;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.dto.LoginDTO;
import com.src.main.service.Service;
import com.src.main.util.TokenUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final Service service;
    private final TokenUtils tokenUtils;

    public AdminController(Service service, TokenUtils tokenUtils) {
        this.service = service;
        this.tokenUtils = tokenUtils;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> adminLogin(@Valid @RequestBody LoginDTO login) {

        ResponseEntity<Map<String, String>> res = service.validateAdmin(login);
        if (res.getStatusCode() != HttpStatus.OK) {
            return res;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, tokenUtils.tokenCookie(res.getBody().get("res"), Duration.ofDays(7)))
                .body(res.getBody());
    }



}
