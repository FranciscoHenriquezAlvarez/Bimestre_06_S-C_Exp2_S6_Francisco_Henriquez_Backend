package com.duoc.backend.service.impl;

import com.duoc.backend.dto.request.AppointmentRequest;
import com.duoc.backend.exception.BusinessRuleException;
import com.duoc.backend.exception.ResourceNotFoundException;
import com.duoc.backend.model.Appointment;
import com.duoc.backend.model.Patient;
import com.duoc.backend.repository.AppointmentRepository;
import com.duoc.backend.repository.PatientRepository;
import com.duoc.backend.service.AppointmentService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;

@Service
public class AppointmentServiceImpl implements AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.patientRepository = patientRepository;
    }

    @Override
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    @Override
    public Appointment getAppointmentById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cita no encontrada con id " + id));
    }

    @Override
    public Appointment saveAppointment(AppointmentRequest request) {
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con id " + request.getPatientId()));

        try {
            Appointment appointment = new Appointment();
            appointment.setPatient(patient);
            appointment.setDate(LocalDate.parse(request.getDate()));
            appointment.setTime(LocalTime.parse(request.getTime()));
            appointment.setReason(request.getReason());
            appointment.setVeterinarian(request.getVeterinarian());

            return appointmentRepository.save(appointment);
        } catch (DateTimeParseException ex) {
            throw new BusinessRuleException("Formato de fecha u hora invalido");
        }
    }

    @Override
    public void deleteAppointment(Long id) {
        if (!appointmentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Cita no encontrada con id " + id);
        }
        appointmentRepository.deleteById(id);
    }
}
