package com.src.main.service;

import java.nio.charset.StandardCharsets;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.src.main.repository.AdminRepository;
import com.src.main.repository.DoctorRepository;
import com.src.main.repository.PatientRepository;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class TokenService {

    @Value("${jwt.secret}")
    private String jwtSecret;

    public SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
    }

    private final AdminRepository adminRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public TokenService(AdminRepository adminRepository, DoctorRepository doctorRepository, PatientRepository patientRepository) {
        this.adminRepository = adminRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    public String generateToken(String identifier) {
        return Jwts.builder()
                .subject(identifier)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000)) // 7 days
                .signWith(getSigningKey())
                .compact();
    }

    public String extractIdentifier(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token) // throws if signature invalid or expired
                .getPayload()
                .getSubject();
    }

    public boolean validateToken(String token, String role) {
        try {
            String identifier = extractIdentifier(token);
            return switch (role) {
                case "admin" ->
                    adminRepository.findByUsername(identifier) != null;
                case "doctor" ->
                    doctorRepository.findByEmail(identifier) != null;
                case "patient" ->
                    patientRepository.findByEmail(identifier) != null;
                default ->
                    false;
            };
        } catch (Exception e) {
            return false;
        }
    }
}
