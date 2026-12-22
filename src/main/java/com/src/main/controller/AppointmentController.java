package com.src.main.controller;

import java.time.LocalDate;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.src.main.model.Appointment;
import com.src.main.service.AppointmentService;
import com.src.main.service.Service;

@RestController
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final Service service;

    public AppointmentController(AppointmentService appointmentService, Service service) {
        this.appointmentService = appointmentService;
        this.service = service;

    }

    @GetMapping("/{date}/{patientName}/{token}")
    public ResponseEntity<Map<String, Object>> getAppointment(@PathVariable("date") LocalDate date, @PathVariable("patientName") String patientName, @PathVariable("token") String token) {
        if (service.validateToken(token, "doctor").getStatusCode() != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.BAD_REQUEST);
        }

        return appointmentService.getAppointment(patientName, date, token);
    }

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> bookAppointment(@PathVariable String token, @RequestBody Appointment appointment) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "patient");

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

    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateAppointment(@PathVariable String token, @RequestBody Appointment appointment) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "patient");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return appointmentService.updateAppointment(appointment);
    }

    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> cancelAppointment(@PathVariable("id") Long id, @PathVariable("token") String token) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "patient");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return appointmentService.cancelAppointment(id, token);
    }

}
