package com.duoc.backend.service;

import com.duoc.backend.dto.request.PatientRequest;
import com.duoc.backend.model.Patient;

import java.util.List;

public interface PatientService {
    List<Patient> getAllPatients();
    Patient getPatientById(Long id);
    Patient savePatient(PatientRequest request);
    void deletePatient(Long id);
}
