package com.src.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.src.main.model.Patient;

public interface PatientRepository extends JpaRepository<Patient, Long > {

    public Patient findByEmail(String email);

    public Patient findByEmailOrPhone(String email, String phone);

}
