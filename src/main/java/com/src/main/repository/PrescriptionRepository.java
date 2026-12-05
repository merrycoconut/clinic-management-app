package com.src.main.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.src.main.model.Prescription;

import java.util.List;

public interface PrescriptionRepository extends MongoRepository<Prescription, String>{

    public List<Prescription> findByAppointmentId(Long appointmentId);
}
