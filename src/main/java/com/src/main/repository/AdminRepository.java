package com.src.main.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.src.main.model.Admin;

public interface AdminRepository extends JpaRepository<Admin, Long> {

    public Admin findByUsername(String username);
}

