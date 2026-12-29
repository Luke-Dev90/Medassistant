package com.lukedev90.medassistant.repository;

import com.lukedev90.medassistant.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {
    List<Doctor> findBySpecialtyIgnoreCase(String speciality);
    List<Doctor> findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCase(
            String firstName,String lastName,String specialty);
}
