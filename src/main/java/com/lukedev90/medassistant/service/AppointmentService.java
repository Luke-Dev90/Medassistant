package com.lukedev90.medassistant.service;

import com.lukedev90.medassistant.dto.AppointmentInfo;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentService {
    List<AppointmentInfo> findAvailableAppointments(String specialty, LocalDate date);
    String bookAppointment(String specialty, LocalDate date, LocalTime time, Long patientId);
}
