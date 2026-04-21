package com.duoc.backend.controller;

import com.duoc.backend.dto.request.AppointmentRequest;
import com.duoc.backend.dto.response.AppointmentResponse;
import com.duoc.backend.model.Appointment;
import com.duoc.backend.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/appointment")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public List<AppointmentResponse> getAllAppointments() {
        return appointmentService.getAllAppointments().stream()
                .map(AppointmentResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public AppointmentResponse getAppointmentById(@PathVariable Long id) {
        Appointment appointment = appointmentService.getAppointmentById(id);
        return AppointmentResponse.fromEntity(appointment);
    }

    @PostMapping
    public AppointmentResponse saveAppointment(@RequestBody AppointmentRequest request) {
        // Este endpoint recibe patientId para asegurar que la cita quede vinculada al paciente desde la API REST.
        Appointment appointment = appointmentService.saveAppointment(request);
        return AppointmentResponse.fromEntity(appointment);
    }

    @DeleteMapping("/{id}")
    public void deleteAppointment(@PathVariable Long id) {
        appointmentService.deleteAppointment(id);
    }
}
