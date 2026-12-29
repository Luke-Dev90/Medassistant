package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.dto.DoctorInfo;

import java.util.List;

public interface DoctorService {
    List<DoctorInfo> searchDoctors(String query);
}
