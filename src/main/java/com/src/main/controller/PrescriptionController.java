package com.src.main.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.model.Prescription;
import com.src.main.service.PrescriptionService;
import com.src.main.service.Service;
import com.src.main.util.TokenUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("${api.path}" + "prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final Service service;
    private final TokenUtils tokenUtils;

    public PrescriptionController(PrescriptionService prescriptionService, Service service, TokenUtils tokenUtils) {
        this.prescriptionService = prescriptionService;
        this.service = service;
        this.tokenUtils = tokenUtils;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> savePrescription(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody Prescription prescription
    ) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(tokenUtils.extractToken(authHeader), "doctor");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return prescriptionService.savePrescription(prescription);
    }

    @GetMapping("/{appointmentId}")
    public ResponseEntity<Map<String, Object>> getPrescriptionByAppointmentId(
            @PathVariable("appointmentId") Long appointmentId,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {

        HttpStatusCode tokenValidationCode = service.validateToken(tokenUtils.extractToken(authHeader), "doctor").getStatusCode();
        if (tokenValidationCode != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), tokenValidationCode);
        }
        return prescriptionService.getPrescription(appointmentId);
    }

}
