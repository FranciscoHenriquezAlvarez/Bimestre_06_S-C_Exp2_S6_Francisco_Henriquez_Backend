package com.duoc.backend.service.impl;

import com.duoc.backend.dto.request.PatientRequest;
import com.duoc.backend.exception.ResourceNotFoundException;
import com.duoc.backend.model.Patient;
import com.duoc.backend.repository.PatientRepository;
import com.duoc.backend.service.PatientService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PatientServiceImpl implements PatientService {

    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    @Override
    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Paciente no encontrado con id " + id));
    }

    @Override
    public Patient savePatient(PatientRequest request) {
        Patient patient = request.toEntity();
        return patientRepository.save(patient);
    }

    @Override
    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Paciente no encontrado con id " + id);
        }
        patientRepository.deleteById(id);
    }
}
