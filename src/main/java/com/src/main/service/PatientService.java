package com.src.main.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.src.main.dto.AppointmentDTO;
import com.src.main.model.Appointment;
import com.src.main.model.Patient;
import com.src.main.repository.AppointmentRepository;
import com.src.main.repository.PatientRepository;

@Service
public class PatientService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final TokenService tokenService;

    public PatientService(AppointmentRepository appointmentRepository,
            PatientRepository patientRepository,
            TokenService tokenService) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
        this.tokenService = tokenService;
    }

    public int createPatient(Patient patient) {
        if (patient == null) {
            return 0; // failure
        }

        if (patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone()) != null) {
            return -1; // Patient already exists. 
        }

        try {
            patientRepository.save(patient);
            return 1; //success
        } catch (Exception e) {
            System.err.println(e);
            return 0; // failure
        }

    }

    public ResponseEntity<Map<String, Object>> getPatientAppointment(Long id, String token) {
        if (id == null || !patientRepository.existsById(id)) {
            return new ResponseEntity<>(Map.of("message", "Invalid patient. "), HttpStatus.UNAUTHORIZED);
        }

        if (!tokenService.validateToken(token, "patient")) {
            return new ResponseEntity<>(
                    Map.of("message", "Invalid token. "),
                    HttpStatus.UNAUTHORIZED);
        }

        String email = tokenService.extractIdentifier(token);
        Patient patient = patientRepository.findByEmail(email);

        if (patient == null || !patient.getId().equals(id)) {
            return new ResponseEntity<>(
                    Map.of("message", "Can not authorize your account. "),
                    HttpStatus.UNAUTHORIZED);
        }

        List<AppointmentDTO> dtos = appointmentRepository.findByPatientId(id).stream().map(appo -> toDTO(appo)).toList();

        return new ResponseEntity<>(Map.of("res", dtos), HttpStatus.OK);

    }

    public ResponseEntity<Map<String, Object>> filterByCondition(String condition, Long id) {
        if (!isValidCondition(condition) || id == null) {
            return new ResponseEntity<>(
                    Map.of("message", "Invalid input. "),
                    HttpStatus.BAD_REQUEST);
        }

        List<Appointment> appoList = appointmentRepository.findByPatientId(id);

        LocalDateTime now = LocalDateTime.now();

        List<Appointment> filterdAppo = appoList.stream()
                .filter(appo -> condition.equalsIgnoreCase("past")
                        ? appo.getAppointmentTime().isBefore(now)
                        : appo.getAppointmentTime().isAfter(now))
                .toList();
        return new ResponseEntity<>(
                Map.of("res", filterdAppo),
                HttpStatus.OK);
    }

    public ResponseEntity<Map<String, Object>> filterByDoctor(String name, Long patientId) {
        if (name == null || name.isBlank() || patientId == null) {
            return new ResponseEntity<>(Map.of("message", "Invalid input. "), HttpStatus.BAD_REQUEST);
        }

        List<Appointment> filterdAppo = appointmentRepository.filterByDoctorNameAndPatientId(name, patientId);

        return new ResponseEntity<>(Map.of("res", filterdAppo), HttpStatus.OK);
    }

    public ResponseEntity<Map<String, Object>> filterByDoctorAndCondition(String condition, String name, Long patientId) {
        if (!isValidCondition(condition) || name == null || name.isBlank() || patientId == null) {
            return new ResponseEntity<>(
                    Map.of("message", "Invalid input. "),
                    HttpStatus.BAD_REQUEST);
        }

        List<Appointment> appoList = appointmentRepository.filterByDoctorNameAndPatientId(name, patientId);

        LocalDateTime now = LocalDateTime.now();

        List<Appointment> filterdAppo = appoList.stream()
                .filter(appo -> condition.equalsIgnoreCase("past")
                        ? appo.getAppointmentTime().isBefore(now)
                        : appo.getAppointmentTime().isAfter(now))
                .toList();
        return new ResponseEntity<>(
                Map.of("res", filterdAppo), HttpStatus.OK);
    }

    public ResponseEntity<Map<String, Object>> getPatientDetails(String token) {
        if (token == null || !tokenService.validateToken(token, "patient")) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }

        String email = tokenService.extractIdentifier(token);
        Patient patient = patientRepository.findByEmail(email);

        if (patient == null) {
            return new ResponseEntity<>(Map.of("message", "Patient not found.  "), HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(Map.of("res", patient), HttpStatus.OK);
    }

    private AppointmentDTO toDTO(Appointment a) {
        return new AppointmentDTO(
                a.getId(),
                a.getDoctor().getId(), a.getDoctor().getName(),
                a.getPatient().getId(), a.getPatient().getName(),
                a.getPatient().getPhone(), a.getPatient().getAddress(),
                a.getStatus(), a.getAppointmentTime());
    }

    private boolean isValidCondition(String condition) {
        return condition != null
                && (condition.equalsIgnoreCase("past")
                || condition.equalsIgnoreCase("future"));
    }

}
