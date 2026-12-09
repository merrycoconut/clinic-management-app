package com.src.main.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.src.main.service.TokenService;

@Controller
public class DashboardController {

    @Autowired
    private TokenService tokenValidationService;

    @GetMapping("/admin/{token}")
    public String adminDashboard(@PathVariable String token) {

        if (!tokenValidationService.validateToken(token, "admin")) {
            return "redirect:/"; // redirect to homepage
        }

        return "pages/adminDashboard";

    }

    @GetMapping("/doctor/{token}")
    public String doctorDashboard(@PathVariable String token) {
        if (!tokenValidationService.validateToken(token, "doctor")) {
            return "redirect:/"; // redirect to homepage
        }

        return "pages/doctorDashboard";
    }
}
