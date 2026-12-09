package com.src.main.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.src.main.model.Appointment;
import com.src.main.repository.AppointmentRepository;
import com.src.main.repository.DoctorRepository;

@Service
public class ValidationService {

    private DoctorRepository doctorRepository;
    private AppointmentRepository appointmentRepository;

    public ValidationService(DoctorRepository doctorRepository, AppointmentRepository appointmentRepository) {
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
    }

    public Map<String, String> validateAppointment(Appointment appointment) {

        if (appointment == null || appointment.getDoctor() == null || appointment.getDoctor().getId() == null) {
            return Map.of("status", "false", "message", "Invalid appointment. ");
        }

        LocalDateTime appointmentTime = appointment.getAppointmentTime();
        if (appointmentTime == null || !appointmentTime.isAfter(LocalDateTime.now())) {
            return Map.of("status", "false", "message", "Appointment time must be in the future. ");
        }

        Long doctorId = appointment.getDoctor().getId();
        if (!doctorRepository.existsById(doctorId)) {
            return Map.of("status", "false", "message", "Invalid doctor id. ");
        }

        LocalDateTime start = appointmentTime.minusHours(1).plusSeconds(1);
        LocalDateTime end = appointmentTime.plusHours(1).minusSeconds(1);

        List<Appointment> overlap = appointmentRepository.findByDoctorIdAndAppointmentTimeBetween(doctorId, start, end);
        if (!overlap.isEmpty()) {
            return Map.of("status", "false", "message", "This appointment time is not available. Please choose another time. ");
        }
        return Map.of("status", "true", "message", "Appointment is valid. ");
    }
}
