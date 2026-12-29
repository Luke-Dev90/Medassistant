package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.dto.PatientInfo;
import com.lukedev90.medassistant.model.Patient;
import com.lukedev90.medassistant.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientServiceImpl implements PatientService{

    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    @Override
    public PatientInfo getPatientInfo(Long patientId) {
        return patientRepository.findById(patientId)
                .map(this::toPatientInfo)
                .orElse(null);
    }

    private PatientInfo toPatientInfo(Patient patient){
        return new PatientInfo(
                patient.getFirstName(),
                patient.getLastName(),
                patient.getDateOfBirth().toString(),
                patient.getAllergies(),
                patient.getConditions()
        );
    }
}
