package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.dto.DoctorInfo;
import com.lukedev90.medassistant.model.Doctor;
import com.lukedev90.medassistant.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorServiceImpl implements DoctorService{

    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    @Override
    public List<DoctorInfo> searchDoctors(String query){
        return doctorRepository.
                findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrSpecialtyContainingIgnoreCase(query,query,query)
                .stream()
                .map( this::toDoctorInfo).toList();
    }

    private DoctorInfo toDoctorInfo(Doctor doctor){
        return new DoctorInfo(
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getSpecialty(),
                doctor.getLicenseNumber(),
                doctor.getPhone(),
                doctor.getOffice()
        );
    }
}
