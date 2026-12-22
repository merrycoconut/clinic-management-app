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

import com.src.main.dto.LoginDTO;
import com.src.main.model.Doctor;
import com.src.main.service.DoctorService;
import com.src.main.service.Service;

@RestController
@RequestMapping("${api.path}" + "doctor")
public class DoctorController {

    public final DoctorService doctorService;
    public final Service service;

    public DoctorController(DoctorService doctorService, Service service) {
        this.doctorService = doctorService;
        this.service = service;
    }

    @GetMapping("/availability/{user}/{doctorId}/{date}/{token}")
    public ResponseEntity<Map<String, Object>> getDoctorAvailability(@PathVariable("user") String user, @PathVariable("doctorId") Long doctorId, @PathVariable("date") LocalDate date, @PathVariable("token") String token) {
        if (service.validateToken(token, user).getStatusCode() != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(Map.of("res", doctorService.getDoctorAvailability(doctorId, date)), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDoctors() {
        return new ResponseEntity<>(Map.of("res", doctorService.getDoctors()), HttpStatus.OK);
    }

    @PostMapping("/{token}")
    public ResponseEntity<Map<String, String>> addNewDoctor(@PathVariable("token") String token, @RequestBody Doctor doctor) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "admin");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return switch (doctorService.saveDoctor(doctor)) {
            case -1 ->
                new ResponseEntity<>(Map.of("message", "Doctor already exists. "), HttpStatus.CONFLICT);
            case 1 ->
                new ResponseEntity<>(Map.of("message", "Doctor added to db successfully. "), HttpStatus.OK);
            default ->
                new ResponseEntity<>(Map.of("message", "Some internal error occurred. "), HttpStatus.INTERNAL_SERVER_ERROR);
        };
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> doctorLogin(@RequestBody LoginDTO login) {
        return doctorService.validateDoctor(login);
    }

    @PutMapping("/{token}")
    public ResponseEntity<Map<String, String>> updateDoctorDetails(@PathVariable("token") String token, @RequestBody Doctor doctor) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "admin");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return switch (doctorService.updateDoctor(doctor)) {
            case -1 ->
                new ResponseEntity<>(Map.of("message", "Doctor not found. "), HttpStatus.NOT_FOUND);
            case 1 ->
                new ResponseEntity<>(Map.of("message", "Doctor updated successfully. "), HttpStatus.OK);
            default ->
                new ResponseEntity<>(Map.of("message", "Some internal error occurred. "), HttpStatus.INTERNAL_SERVER_ERROR);
        };

    }

    @DeleteMapping("/{id}/{token}")
    public ResponseEntity<Map<String, String>> deleteDoctor(@PathVariable("id") Long id, @PathVariable("token") String token) {
        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(token, "admin");

        if (tokenValidation.getStatusCode() != HttpStatus.OK) {
            return tokenValidation;
        }

        return switch (doctorService.deleteDoctor(id)) {
            case -1 ->
                new ResponseEntity<>(Map.of("message", "Doctor not found with id " + id), HttpStatus.NOT_FOUND);
            case 1 ->
                new ResponseEntity<>(Map.of("message", "Doctor deleted successfully. "), HttpStatus.OK);
            default ->
                new ResponseEntity<>(Map.of("message", "Some internal error occurred. "), HttpStatus.INTERNAL_SERVER_ERROR);
        };
    }

    @GetMapping("/filter/{name}/{time}/{specialty}")
    public ResponseEntity<Map<String, Object>> filterDoctors(@PathVariable("name") String name, @PathVariable("time") String time, @PathVariable("specialty") String specialty) {
        Map<String, Object> res = service.filterDoctor(name, specialty, time);

        if (!res.containsKey("res")) {
            return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(res, HttpStatus.OK);
    }
}
