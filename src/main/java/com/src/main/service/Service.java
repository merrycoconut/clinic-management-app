package com.src.main.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.src.main.dto.LoginDTO;
import com.src.main.model.Admin;
import com.src.main.model.Appointment;
import com.src.main.model.Doctor;
import com.src.main.model.Patient;
import com.src.main.repository.AdminRepository;
import com.src.main.repository.DoctorRepository;
import com.src.main.repository.PatientRepository;

@org.springframework.stereotype.Service
public class Service {

    private final TokenService tokenService;
    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final DoctorService doctorService;
    private final PatientService patientService;

    public Service(TokenService tokenService, AdminRepository adminRepository, DoctorRepository doctorRepository, PatientRepository patientRepository, DoctorService doctorService, PatientService patientService) {
        this.tokenService = tokenService;
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.doctorService = doctorService;
        this.patientService = patientService;
    }

    public ResponseEntity<Map<String, String>> validateToken(String token, String user) {
        if (token == null || token.isBlank() || user == null || user.isBlank()) {
            return new ResponseEntity<>(Map.of("message", "Invalid input. "), HttpStatus.BAD_REQUEST);
        }

        if (!tokenService.validateToken(token, user)) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.UNAUTHORIZED);
        }
        return new ResponseEntity<>(Map.of("message", "Valid successfully. "), HttpStatus.OK);
    }

    public ResponseEntity<Map<String, String>> validateAdmin(LoginDTO login) {
        if (login == null) {
            return new ResponseEntity<>(Map.of("message", "Invalid admin"), HttpStatus.BAD_REQUEST);
        }

        try {
            Admin admin = adminRepository.findByUsername(login.getIdentifier());
            if (admin == null || !login.getPassword().equals((admin.getpassword()))) {
                return new ResponseEntity<>(Map.of("message", "Invalid credentials. "), HttpStatus.UNAUTHORIZED);
            }

            String token = tokenService.generateToken(login.getIdentifier());
            return new ResponseEntity<>(Map.of("res", token), HttpStatus.OK);
        } catch (Exception e) {
            System.err.println(e);
            return new ResponseEntity<>(Map.of("message", "Internal error. "), HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    public Map<String, Object> filterDoctor(String name, String specialty, String time) {
        if (name == null) {
            name = "";
        }
        if (specialty == null) {
            specialty = "";
        }
        if (time == null) {
            time = "";
        }

        Map<String, Object> res = new HashMap<>();

        if (name.isBlank() && specialty.isBlank() && time.isBlank()) {
            res = Map.of("res", doctorService.getDoctors());
        }

        if (!name.isBlank() && !specialty.isBlank() && !time.isBlank()) {
            res = doctorService.filterDoctorsByNameSpecilityandTime(name, specialty, time);
        }

        if (!name.isBlank() && specialty.isBlank() && !time.isBlank()) {
            res = doctorService.filterDoctorByNameAndTime(name, time);
        }

        if (!name.isBlank() && !specialty.isBlank() && time.isBlank()) {
            res = doctorService.filterDoctorByNameAndSpecility(name, specialty);
        }

        if (name.isBlank() && !specialty.isBlank() && !time.isBlank()) {
            res = doctorService.filterDoctorByTimeAndSpecility(specialty, time);
        }

        if (!name.isBlank() && specialty.isBlank() && time.isBlank()) {
            res = doctorService.findDoctorByName(name);
        }

        if (name.isBlank() && !specialty.isBlank() && time.isBlank()) {
            res = doctorService.filterDoctorBySpecility(specialty);
        }

        if (name.isBlank() && specialty.isBlank() && !time.isBlank()) {
            res = doctorService.filterDoctorsByTime(time);
        }

        return res;
    }

    public int validateAppointment(Appointment appointment) {
        Long doctorId = appointment.getDoctor().getId();

        Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);

        if (!doctorOpt.isPresent()) {
            return -1; // doctor doesn't exist
        }

        LocalDateTime appoStart = appointment.getAppointmentTime();

        List<String> availability = doctorService.getDoctorAvailability(doctorId, appoStart.toLocalDate());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        String appoStartStr = appoStart.format(formatter);
        String appoEndStr = appointment.getEndTime().format(formatter);

        if (!availability.contains(appoStartStr + "-" + appoEndStr)) {
            return 0; // appointment time is unavailable
        }

        return 1; // appointment time is valid
    }

    public boolean validatePatient(Patient patient) {
        if (patient == null) {
            return false;
        }

        return patientRepository.findByEmailOrPhone(patient.getEmail(), patient.getPhone()) == null;
    }

    public ResponseEntity<Map<String, String>> validatePatientLogin(LoginDTO login) {
        if (login == null) {
            return new ResponseEntity<>(Map.of("message", "Invalid login. "), HttpStatus.BAD_REQUEST);
        }

        try {
            Patient patient = patientRepository.findByEmail(login.getIdentifier());
            if (patient == null || !patient.getPassword().equals(login.getPassword())) {
                return new ResponseEntity<>(Map.of("message", "Invalid login. "), HttpStatus.BAD_REQUEST);
            }

            String token = tokenService.generateToken(login.getIdentifier());

            return new ResponseEntity<>(Map.of("res", token), HttpStatus.OK);
        } catch (Exception e) {
            System.err.println(e);
            return new ResponseEntity<>(Map.of("message", "Internal error. "), HttpStatus.INTERNAL_SERVER_ERROR);
        }

    }

    public ResponseEntity<Map<String, Object>> filterPatient(String condition, String name, String token) {
        if (token == null) {
            return new ResponseEntity<>(Map.of("message", "Invalid token. "), HttpStatus.BAD_REQUEST);
        }

        String patientEmail = tokenService.extractIdentifier(token);
        Long patientId = patientRepository.findByEmail(patientEmail).getId();

        if ((condition != null && !condition.isBlank()) && (name == null || name.isBlank())) {
            return patientService.filterByCondition(condition, patientId);
        }

        if ((name != null && !name.isBlank()) && (condition == null || condition.isBlank())) {
            return patientService.filterByDoctor(name, patientId);
        }

        return patientService.filterByDoctorAndCondition(condition, name, patientId);
    }

}
