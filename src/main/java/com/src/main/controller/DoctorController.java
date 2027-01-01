package com.src.main.controller;

import java.time.Duration;
import java.time.LocalDate;
import java.util.Map;

import org.springframework.http.HttpHeaders;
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

import com.src.main.dto.LoginDTO;
import com.src.main.model.Doctor;
import com.src.main.service.DoctorService;
import com.src.main.service.Service;
import com.src.main.util.TokenUtils;

import jakarta.validation.Valid;

@RestController
@RequestMapping("${api.path}" + "doctor")
public class DoctorController {

    public final DoctorService doctorService;
    public final Service service;
    public final TokenUtils tokenUtils;

    public DoctorController(DoctorService doctorService, Service service, TokenUtils tokenUtils) {
        this.doctorService = doctorService;
        this.service = service;
        this.tokenUtils = tokenUtils;
    }

    @GetMapping("/availability/{user}/{doctorId}/{date}")
    public ResponseEntity<Map<String, Object>> getDoctorAvailability(
            @PathVariable("user") String user,
            @PathVariable("doctorId") Long doctorId,
            @PathVariable("date") LocalDate date,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        HttpStatusCode tokenValidationCode = service.validateToken(tokenUtils.extractToken(authHeader), user).getStatusCode();
        if (tokenValidationCode != HttpStatus.OK) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), tokenValidationCode);
        }

        return new ResponseEntity<>(Map.of("res", doctorService.getDoctorAvailability(doctorId, date)), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getDoctors() {
        return new ResponseEntity<>(Map.of("res", doctorService.getDoctors()), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> addNewDoctor(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody Doctor doctor) {

        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(tokenUtils.extractToken(authHeader), "admin");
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
        ResponseEntity<Map<String, String>> res = doctorService.validateDoctor(login);
        if (res.getStatusCode() != HttpStatus.OK){
            return res;
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, tokenUtils.tokenCookie(res.getBody().get("res"), Duration.ofDays(7)))
                .body(res.getBody());
    }

    @PutMapping
    public ResponseEntity<Map<String, String>> updateDoctorDetails(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @Valid @RequestBody Doctor doctor) {

        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(tokenUtils.extractToken(authHeader), "admin");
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteDoctor(
            @PathVariable("id") Long id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        ResponseEntity<Map<String, String>> tokenValidation = service.validateToken(tokenUtils.extractToken(authHeader), "admin");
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

    @GetMapping("/filter")
    public ResponseEntity<Map<String, Object>> filterDoctors(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "time", required = false) String time,
            @RequestParam(value = "specialty", required = false) String specialty) {
        Map<String, Object> res = service.filterDoctor(name, specialty, time);

        if (!res.containsKey("res")) {
            return new ResponseEntity<>(res, HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(res, HttpStatus.OK);
    }

}
