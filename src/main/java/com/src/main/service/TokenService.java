// Todo: to be complete
package com.src.main.service;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import com.src.main.repository.AdminRepository;
import com.src.main.repository.DoctorRepository;
import com.src.main.repository.PatientRepository;

@Service
public class TokenService {

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public TokenService(AdminRepository adminRepository, DoctorRepository doctorRepository, PatientRepository patientRepository) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    public String generateToken(String identifier) {
        return "";
    }

    public String extractIdentifier(String token) {
        return "";
    }

    public boolean validateToken(String token, String role) {
        return false;
    }

    public SecretKey getSigningKey() {

    }
}
