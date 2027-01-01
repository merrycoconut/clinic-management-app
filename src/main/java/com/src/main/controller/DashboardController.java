package com.src.main.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;

import com.src.main.service.TokenService;
import com.src.main.util.TokenUtils;

@Controller
public class DashboardController {

    private final TokenService tokenService;
    private final TokenUtils tokenUtils;

    public DashboardController(TokenService tokenService, TokenUtils tokenUtils) {
        this.tokenService = tokenService;
        this.tokenUtils = tokenUtils;
    }

    @GetMapping("/dashboard/admin")
    public String adminDashboard(
            @CookieValue(value = "token", required = false) String token
    ) {
        if (!tokenService.validateToken(token, "admin")) {
            return "redirect:/";
        }
        return "pages/adminDashboard";
    }

    @GetMapping("/dashboard/doctor")
    public String doctorDashboard(
        @CookieValue(value="token", required=false)String token
    ) {
        if (!tokenService.validateToken(token, "doctor")) {
            return "redirect:/";
        }

        return "pages/doctorDashboard";
    }

    @GetMapping("/dashboard/patient")
    public String patientDashboard(
            @CookieValue(value = "token", required = false) String token
    ) {
        if (!tokenService.validateToken(token, "patient")) {
            return "redirect:/";
        }
        return "pages/patientDashboard";
    }
}
