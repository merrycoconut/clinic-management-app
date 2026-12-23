package com.src.main.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.model.Appointment;
import com.src.main.service.AppointmentService;
import com.src.main.service.Service;
import com.src.main.util.TokenUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final Service service;
    private final TokenUtils tokenUtils;

    public AppointmentController(AppointmentService appointmentService, Service service, TokenUtils tokenUtils) {
        this.appointmentService = appointmentService;
        this.service = service;
        this.tokenUtils = tokenUtils;
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAppointment(
            @RequestParam("date") LocalDate date,
            @RequestParam(value = "patientname", required = false) String patientName,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        String token = tokenUtils.extractToken(authHeader);
        HttpStatusCode tokenValidationCode = service.validateToken(token, "doctor").getStatusCode();
        if (tokenValidationCode != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), tokenValidationCode);
        }

        return appointmentService.getAppointment(patientName, date, token);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> bookAppointment(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody Appointment appointment) {

        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(tokenUtils.extractToken(authHeader), "patient");
        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        int result = service.validateAppointment(appointment);
        if (result == -1) {
            return new ResponseEntity<>(Map.of("message", "Invalid doctor id."), HttpStatus.BAD_REQUEST);
        }
        if (result == 0) {
            return new ResponseEntity<>(Map.of("message", "Appointment time is unavailable."), HttpStatus.BAD_REQUEST);
        }

        return appointmentService.bookAppointment(appointment);
    }

    @PutMapping
    public ResponseEntity<Map<String, String>> updateAppointment(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody Appointment appointment) {

        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(tokenUtils.extractToken(authHeader), "patient");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return appointmentService.updateAppointment(appointment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> cancelAppointment(
            @PathVariable("id") Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        String token = tokenUtils.extractToken(authHeader);
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "patient");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return appointmentService.cancelAppointment(id, token);
    }

}
