package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.dto.PatientInfo;

public interface PatientService {
    PatientInfo getPatientInfo(Long patientId);
}
