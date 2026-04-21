package com.duoc.backend.service.impl;

import com.duoc.backend.dto.request.MedicationRequest;
import com.duoc.backend.exception.ResourceNotFoundException;
import com.duoc.backend.model.Medication;
import com.duoc.backend.repository.MedicationRepository;
import com.duoc.backend.service.MedicationService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicationServiceImpl implements MedicationService {

    private final MedicationRepository medicationRepository;

    public MedicationServiceImpl(MedicationRepository medicationRepository) {
        this.medicationRepository = medicationRepository;
    }

    @Override
    public List<Medication> getAllMedications() {
        return medicationRepository.findAll();
    }

    @Override
    public Medication getMedicationById(Long id) {
        return medicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Medicamento no encontrado con id " + id));
    }

    @Override
    public Medication saveMedication(MedicationRequest request) {
        Medication medication = request.toEntity();
        return medicationRepository.save(medication);
    }

    @Override
    public void deleteMedication(Long id) {
        if (!medicationRepository.existsById(id)) {
            throw new ResourceNotFoundException("Medicamento no encontrado con id " + id);
        }
        medicationRepository.deleteById(id);
    }
}
