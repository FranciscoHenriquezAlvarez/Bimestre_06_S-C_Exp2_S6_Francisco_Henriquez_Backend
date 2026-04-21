package com.duoc.backend.service;

import com.duoc.backend.dto.request.AppointmentRequest;
import com.duoc.backend.model.Appointment;

import java.util.List;

public interface AppointmentService {
    List<Appointment> getAllAppointments();
    Appointment getAppointmentById(Long id);
    Appointment saveAppointment(AppointmentRequest request);
    void deleteAppointment(Long id);
}
