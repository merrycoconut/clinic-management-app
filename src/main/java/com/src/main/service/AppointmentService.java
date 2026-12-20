package com.src.main.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.src.main.model.Appointment;
import com.src.main.repository.AppointmentRepository;
import com.src.main.repository.DoctorRepository;
import com.src.main.repository.PatientRepository;

@Service
// Create a service class to handle operations related to appointments, 
// including booking, updating, canceling, and retrieving appointments.
public class AppointmentService {

    private AppointmentRepository appointmentRepository;
    private PatientRepository patientRepository;
    private DoctorRepository doctorRepository;
    private TokenService tokenService;
    private ValidationService validationService;

    public AppointmentService(AppointmentRepository appointmentRepository, PatientRepository patientRepository, DoctorRepository doctorRepository, ValidationService validationService, TokenService tokenService) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.tokenService = tokenService;
        this.validationService = validationService;
    }

    public ResponseEntity<Map<String, String>> bookAppointment(Appointment appointment) {
        Long doctorId = appointment.getId();
        if (!appointmentRepository.existsById(doctorId)) {
            return new ResponseEntity<>(Map.of("message", "The appointment is already exist. "), HttpStatus.NOT_FOUND);
        }

        Map<String, String> res = validationService.validateAppointment(appointment);
        if (res.get("status").equals("false")) {
            return new ResponseEntity<>(Map.of("message", res.get("message")), HttpStatus.BAD_REQUEST);
        }
        try {
            appointmentRepository.save(appointment);
            return ResponseEntity.ok(Map.of("message", "Appointment book successfully."));
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("message", "Appointment book failed. Please try again later. "), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    //  (Returns a response message indicating success or failure)
    public ResponseEntity<Map<String, String>> updateAppointment(Appointment appointment) {
        Long apponintmentId = appointment.getId();
        if (!appointmentRepository.existsById(apponintmentId)) {
            return new ResponseEntity<>(Map.of("message", "There is no such appointment"), HttpStatus.NOT_FOUND);
        }

        Map<String, String> res = validationService.validateAppointment(appointment);
        if (res.get("status").equals("false")) {
            return new ResponseEntity<>(Map.of("message", res.get("message")), HttpStatus.BAD_REQUEST);
        }

        try {
            appointmentRepository.save(appointment);
            return ResponseEntity.ok(Map.of("message", "Appointment updated successfully. "));
        } catch (Exception e) {
            return new ResponseEntity<>(Map.of("message", "Appointment update failed. Please try again later. "), HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    // For a patient to cancel the appointment
    public ResponseEntity<Map<String, String>> cancelAppointment(Long id, String token) {
        Boolean isValidToken = tokenService.validateToken(token, "patient");
        if (!isValidToken) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }

        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (!appointmentOpt.isPresent()) {
            return new ResponseEntity<>(Map.of("message", "Can not find appointment. "), HttpStatus.BAD_REQUEST);
        }

        appointmentRepository.delete(appointmentOpt.get());
        return ResponseEntity.ok(Map.of("message", "Appointment deleted successfully. "));

    }

    // For a doctor to retrieves the list of appointments on a particular date. 
    public ResponseEntity<Map<String, Object>> getAppointment(String pname, LocalDate date, String token) {
        Boolean isValidToken = tokenService.validateToken(token, "patient");
        if (!isValidToken) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }

        String identifier = tokenService.extractIdentifier(token);
        Long doctorId = doctorRepository.findByEmail(identifier).getId();

        // Get start and end date time
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);

        List<Appointment> res = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end);
        if (res.isEmpty()) {
            return ResponseEntity.ok(Map.of("No appointment found. ", res));
        }

        return ResponseEntity.ok(Map.of("appointment", res));

    }
}
