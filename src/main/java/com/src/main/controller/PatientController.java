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

import com.src.main.dto.LoginDTO;
import com.src.main.model.Patient;
import com.src.main.service.PatientService;
import com.src.main.service.Service;

@RestController
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;
    private final Service service;

    public PatientController(PatientService patientService, Service service) {
        this.patientService = patientService;
        this.service = service;
    }

    @GetMapping("/{token}")
    public ResponseEntity<Map<String, Object>> getPatientDetails(@PathVariable("token") String token) {
        if (service.validateToken(token, "patient").getStatusCode() != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }

        return patientService.getPatientDetails(token);
    }

    @PostMapping()
    public ResponseEntity<Map<String, String>> createNewPatient(@RequestBody Patient patient) {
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
    public ResponseEntity<Map<String, String>> patientLogin(@RequestBody LoginDTO login) {
        return service.validatePatientLogin(login);
    }

    @GetMapping("/{id}/{token}")
    public ResponseEntity<Map<String, Object>> getPatientAppointments(@PathVariable("id") Long id, @PathVariable("token") String token) {
        if (service.validateToken(token, "patient").getStatusCode() != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }

        return patientService.getPatientAppointment(id, token);
    }

    @GetMapping("/filter/{condition}/{name}/{token}")
    public ResponseEntity<Map<String, Object>> filterPatientAppointments(@PathVariable("condition") String condition, @PathVariable("name") String name, @PathVariable("token") String token) {
        if (service.validateToken(token, "patient").getStatusCode() != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }

        return service.filterPatient(condition, name, token);
    }
}
