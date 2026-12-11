package com.src.main.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.src.main.dto.LoginDTO;
import com.src.main.model.Appointment;
import com.src.main.model.Doctor;
import com.src.main.repository.AppointmentRepository;
import com.src.main.repository.DoctorRepository;

@Service
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final TokenService tokenService;

    // Define as class constants inside DoctorService
    private static final Set<String> AM_SLOTS = Set.of(
            "09:00-10:00",
            "10:00-11:00",
            "11:00-12:00"
    );

    private static final Set<String> PM_SLOTS = Set.of(
            "12:00-13:00",
            "13:00-14:00",
            "14:00-15:00",
            "15:00-16:00",
            "16:00-17:00"
    );

    public DoctorService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository, TokenService tokenService) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.tokenService = tokenService;
    }

    public List<String> getDoctorAvailability(Long doctorId, LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(23, 59, 59);
        List<Appointment> appointments = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end);

        Optional<Doctor> doctorOpt = doctorRepository.findById(doctorId);
        List<String> availableTimes = new ArrayList<>();
        if (doctorOpt.isPresent()) {
            availableTimes = doctorOpt.get().getAvailableTimes();
        }

        // filter out booked time from availableTimes
        // 1. get the booked time from appointments
        List<String> bookedAppointments = new ArrayList<>();

        appointments.forEach(appointment -> {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime startTime = appointment.getAppointmentTime().toLocalTime();
            LocalTime endTime = startTime.plusHours(1);
            String bookedAppointment = startTime.format(formatter) + "-" + endTime.format(formatter);

            bookedAppointments.add(bookedAppointment);
        });

        // 2. filter availableTimes from bookedTimes
        return availableTimes.stream()
                .filter(availableTime -> !bookedAppointments.contains(availableTime))
                .toList();

    }

    public int saveDoctor(Doctor doctor) {
        if (doctorRepository.findByEmail(doctor.getEmail()) != null) {
            return -1; // doctor already exists
        }

        try {
            doctorRepository.save(doctor);
            return 1; // success
        } catch (Exception e) {
            System.err.println(e);
            return 0; // internal erroe
        }

    }

    public int updateDoctor(Doctor doctor) {
        if (doctor.getId() == null || !doctorRepository.existsById(doctor.getId())) {
            return -1; // doctor does not exist
        }

        try {
            doctorRepository.save(doctor);
            return 1; // success
        } catch (Exception e) {
            System.err.println(e);
            return 0; // internal error
        }
    }

    public List<Doctor> getDoctors() {
        return doctorRepository.findAll();
    }

    public int deleteDoctor(Long id) {
        if (!doctorRepository.existsById(id)) {
            return -1; // doctor not found
        }

        try {
            appointmentRepository.deleteAllByDoctorId(id);
            doctorRepository.deleteById(id);
            return 1; //success
        } catch (Exception e) {
            System.err.println(e);
            return 0;// internal error
        }
    }

    public ResponseEntity<Map<String, String>> validateDoctor(LoginDTO login) {
        Doctor doctor = doctorRepository.findByEmail(login.getIdentifier());

        if (doctor == null) {
            return new ResponseEntity<>(Map.of("message", "Invalid email. "), HttpStatus.UNAUTHORIZED);
        }

        if (!doctor.getPassword().equals(login.getPassword())) {
            return new ResponseEntity<>(Map.of("message", "Invalid password. "), HttpStatus.UNAUTHORIZED);
        }
        return ResponseEntity.ok(Map.of("res", tokenService.generateToken(doctor.getEmail())));

    }

    public Map<String, Object> findDoctorByName(String name) {
        if (name == null || name.isBlank()) {
            return Map.of("message", "Please enter a doctor name. ");
        }

        try {
            List<Doctor> doctor = doctorRepository.findByNameLike(name);
            return Map.of("res", doctor);
        } catch (Exception e) {
            System.err.println(e);
            return Map.of("message", "Failed find doctor. ");
        }

    }

    public Map<String, Object> filterDoctorsByNameSpecilityandTime(String name, String specialty, String amOrPm) {
        if (name == null || name.isBlank()
                || specialty == null || specialty.isBlank()
                || amOrPm == null || amOrPm.isBlank()) {
            return Map.of("message", "Please enter valid input.");
        }

        List<Doctor> doctors = doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name.trim(), specialty.trim());

        List<Doctor> filteredDoctors = filterDoctorByTime(doctors, amOrPm);
        return Map.of("res", filteredDoctors);

    }

    public Map<String, Object> filterDoctorByNameAndTime(String name, String amOrPm) {
        if (name == null || name.isBlank() || amOrPm == null || amOrPm.isBlank()) {
            return Map.of("message", "Please enter valid input.");
        }

        List<Doctor> filteredDoctors = filterDoctorByTime(doctorRepository.findByNameLike(name.trim()), amOrPm);
        return Map.of("res", filteredDoctors);

    }

    public Map<String, Object> filterDoctorByNameAndSpecility(String name, String specialty) {
        if (name == null || name.isBlank()
                || specialty == null || specialty.isBlank()) {
            return Map.of("message", "Please enter valid input.");
        }

        List<Doctor> doctors = doctorRepository.findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(name.trim(), specialty.trim());

        return Map.of("res", doctors);

    }

    public Map<String, Object> filterDoctorByTimeAndSpecility(String specialty, String amOrPm) {
        if (specialty == null || specialty.isBlank()
                || amOrPm == null || amOrPm.isBlank()) {
            return Map.of("message", "Please enter valid input.");
        }

        List<Doctor> filteredDoctors = filterDoctorByTime(doctorRepository.findBySpecialtyIgnoreCase(specialty.trim()), amOrPm);
        return Map.of("res", filteredDoctors);

    }

    public Map<String, Object> filterDoctorBySpecility(String specialty) {
        if (specialty == null || specialty.isBlank()) {
            return Map.of("message", "Please enter valid input.");
        }

        return Map.of("res", doctorRepository.findBySpecialtyIgnoreCase(specialty.trim()));

    }

    public Map<String, Object> filterDoctorsByTime(String amOrPm) {
        if (amOrPm == null || amOrPm.isBlank()) {
            return Map.of("message", "Please enter valid input. ");
        }

        List<Doctor> doctors = doctorRepository.findAll();

        return Map.of("res", filterDoctorByTime(doctors, amOrPm));

    }

    private List<Doctor> filterDoctorByTime(List<Doctor> doctors, String amOrPm) {
        Set<String> targetSlots = amOrPm.equalsIgnoreCase("AM") ? AM_SLOTS : PM_SLOTS;

        return doctors.stream()
                .filter(d -> d.getAvailableTimes() != null
                        && d.getAvailableTimes().stream().anyMatch(slot -> targetSlots.contains(slot)))
                .toList();

    }

}
