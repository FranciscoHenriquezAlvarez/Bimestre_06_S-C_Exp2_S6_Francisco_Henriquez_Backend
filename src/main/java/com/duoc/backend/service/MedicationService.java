package com.duoc.backend.service;

import com.duoc.backend.dto.request.MedicationRequest;
import com.duoc.backend.model.Medication;

import java.util.List;

public interface MedicationService {
    List<Medication> getAllMedications();
    Medication getMedicationById(Long id);
    Medication saveMedication(MedicationRequest request);
    void deleteMedication(Long id);
}
