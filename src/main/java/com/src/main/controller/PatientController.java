package com.src.main.controller;

import java.time.Duration;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.dto.LoginDTO;
import com.src.main.model.Patient;
import com.src.main.service.PatientService;
import com.src.main.service.Service;
import com.src.main.util.TokenUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final Service service;
    private final TokenUtils tokenUtils;

    public PatientController(PatientService patientService, Service service, TokenUtils tokenUtils) {
        this.patientService = patientService;
        this.service = service;
        this.tokenUtils = tokenUtils;
    }

    @GetMapping("/getdata")
    public ResponseEntity<Map<String, Object>> getPatientDetails(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {

        String token = tokenUtils.extractToken(authHeader);
        HttpStatusCode tokenValidationCode = service.validateToken(token, "patient").getStatusCode();
        if (tokenValidationCode != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), tokenValidationCode);
        }

        return patientService.getPatientDetails(token);
    }

    @PostMapping("/signup")
    public ResponseEntity<Map<String, String>> createNewPatient(
            @Valid @RequestBody Patient patient
    ) {
        return switch (patientService.createPatient(patient)) {
            case 1 ->
                new ResponseEntity<>(Map.of("message", "Signup successfully. "), HttpStatus.CREATED);
            case -1 ->
                new ResponseEntity<>(Map.of("message", "Patient with email id or phone no already exist. "), HttpStatus.CONFLICT);

            default ->
                new ResponseEntity<>(Map.of("message", "Internal server error. "), HttpStatus.INTERNAL_SERVER_ERROR);
        };
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> patientLogin(
            @Valid @RequestBody LoginDTO login
    ) {

        ResponseEntity<Map<String, String>> res = service.validatePatientLogin(login);
        if (res.getStatusCode() != HttpStatus.OK) {
            return res;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE,
                        tokenUtils.tokenCookie(res.getBody().get("res"), Duration.ofDays(7)))
                .body(res.getBody());
    }

    @GetMapping("/{id}/appointments")
    public ResponseEntity<Map<String, Object>> getPatientAppointments(
            @PathVariable("id") Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {

        String token = tokenUtils.extractToken(authHeader);
        HttpStatusCode tokenValidationCode = service.validateToken(token, "patient").getStatusCode();
        if (tokenValidationCode != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), tokenValidationCode);
        }

        return patientService.getPatientAppointment(id, token);
    }

    @GetMapping("/filter")
    public ResponseEntity<Map<String, Object>> filterPatientAppointments(
            @RequestParam(value = "condition", required = false) String condition,
            @RequestParam(value = "name", required = false) String name,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {

        String token = tokenUtils.extractToken(authHeader);
        HttpStatusCode tokenValidationCode = service.validateToken(token, "patient").getStatusCode();
        if (tokenValidationCode != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), tokenValidationCode);
        }

        return service.filterPatient(condition, name, token);
    }
}
