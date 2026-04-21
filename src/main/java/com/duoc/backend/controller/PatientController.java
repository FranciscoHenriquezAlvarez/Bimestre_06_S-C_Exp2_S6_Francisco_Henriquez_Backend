package com.duoc.backend.controller;

import com.duoc.backend.dto.request.PatientRequest;
import com.duoc.backend.dto.response.PatientResponse;
import com.duoc.backend.model.Patient;
import com.duoc.backend.service.PatientService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;


@RestController
@RequestMapping("/patient")
public class PatientController {

    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public List<PatientResponse> getAllPatients() {
        return patientService.getAllPatients().stream()
                .map(PatientResponse::fromEntity)
                .collect(Collectors.toList());
    }

    // Se restringe el id a valores numericos para que /patient/register no sea interpretado como una ruta valida.
    @GetMapping("/{id:\\d+}")
    public PatientResponse getPatientById(@PathVariable Long id) {
        Patient patient = patientService.getPatientById(id);
        return PatientResponse.fromEntity(patient);
    }

    @PostMapping
    public PatientResponse savePatient(@RequestBody PatientRequest request) {
        Patient patient = patientService.savePatient(request);
        return PatientResponse.fromEntity(patient);
    }

    @DeleteMapping("/{id:\\d+}")
    public void deletePatient(@PathVariable Long id) {
        patientService.deletePatient(id);
    }
    
}



