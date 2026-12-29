package com.lukedev90.medassistant.repository;

import com.lukedev90.medassistant.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient,Long> {
}
