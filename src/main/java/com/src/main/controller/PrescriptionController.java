package com.src.main.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.model.Prescription;
import com.src.main.service.PrescriptionService;
import com.src.main.service.Service;

@RestController
@RequestMapping("${api.path}" + "prescription")
public class PrescriptionController {

    private final PrescriptionService prescriptionService;
    private final Service service;

    public PrescriptionController(PrescriptionService prescriptionService, Service service) {
        this.prescriptionService = prescriptionService;
        this.service = service;
    }

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> savePrescription(@PathVariable("token") String token, @RequestBody Prescription prescription) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "doctor");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return prescriptionService.savePrescription(prescription);
    }

    @GetMapping("/{appointmentId}/{token}")
    public ResponseEntity<Map<String, Object>> getPrescriptionByAppointmentId(@PathVariable("appointmentId") Long appointmentId, @PathVariable("token") String token) {
        if (service.validateToken(token, "doctor").getStatusCode() != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }
        return prescriptionService.getPrescription(appointmentId);
    }

}
