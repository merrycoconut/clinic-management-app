package com.src.main.repository;

import java.util.List;

import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import com.src.main.model.Doctor;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    public Doctor findByEmail(String email);

    @Query("SELECT d FROM doctor d WHERE d.name LIKE CONCAT('%', :name, '%')")
    public List<Doctor> findByNameLike(@Param("name") String name);

    @Query("SELECT d FROM doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%')) AND LOWER(specialty) = LOWER(:specialty)")
    public List<Doctor> findByNameContainingIgnoreCaseAndSpecialtyIgnoreCase(@Param("name") String name, @Param("specialty") String specialty);

    @Query("SELECT d FROM doctor d WHERE LOWER(d.specialty) = LOWER(:specialty) ")
    public List<Doctor> findBySpecialtyIgnoreCase(@Param("specialty") String specialty);

}
