package com.src.main.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.src.main.model.Prescription;
import com.src.main.repository.PrescriptionRepository;

@Service
public class PrescriptionService {

    private final PrescriptionRepository prescriptionRepository;

    public PrescriptionService(PrescriptionRepository prescriptionRepository) {
        this.prescriptionRepository = prescriptionRepository;
    }

    public ResponseEntity<Map<String, String>> savePrescription(Prescription prescription) {
        if (prescription == null) {
            return new ResponseEntity<>(Map.of("message", "Empty prescription"), HttpStatus.BAD_REQUEST);
        }

        try {
            prescriptionRepository.save(prescription);
            return new ResponseEntity<>(Map.of("message", "Prescription saved"), HttpStatus.CREATED);
        } catch (Exception e) {
            System.err.println(e);
            return new ResponseEntity<>(Map.of("message", "Failed save prescription. "), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    public ResponseEntity<Map<String, Object>> getPrescription(Long appointmentId) {
        if (appointmentId == null) {
            return new ResponseEntity<>(Map.of("message", "Please enter appointment. "), HttpStatus.BAD_REQUEST);
        }

        try {
            List<Prescription> preList = prescriptionRepository.findByAppointmentId(appointmentId);

            if (preList.isEmpty()) {
                return new ResponseEntity<>(Map.of("message", "Prescription not found. "), HttpStatus.NOT_FOUND);
            }
            return ResponseEntity.ok(Map.of("res", preList));
        } catch (Exception e) {
            System.err.println(e);
            return new ResponseEntity<>(Map.of("message", "Failed get prescription. "), HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
