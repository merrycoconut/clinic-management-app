package com.src.main.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;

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
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {

        if (!tokenService.validateToken(tokenService.extractIdentifier(authHeader), "admin")) {
            return "redirect:/"; // redirect to homepage
        }

        return "pages/adminDashboard";

    }

    @GetMapping("/dashboard/doctor")

    public String doctorDashboard(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        if (!tokenService.validateToken(tokenUtils.extractToken(authHeader), "doctor")) {
            return "redirect:/"; // redirect to homepage
        }

        return "pages/doctorDashboard";
    }

    @GetMapping("/dashboard/patient")
    public String patientDashboard() {
        return "pages/patientDashboard";
    }
}
