package com.duoc.backend.controller;

import com.duoc.backend.dto.request.MedicationRequest;
import com.duoc.backend.dto.response.MedicationResponse;
import com.duoc.backend.model.Medication;
import com.duoc.backend.service.MedicationService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/medication")
public class MedicationController {

    private final MedicationService medicationService;

    public MedicationController(MedicationService medicationService) {
        this.medicationService = medicationService;
    }

    @GetMapping
    public List<MedicationResponse> getAllMedications() {
        return medicationService.getAllMedications().stream()
                .map(MedicationResponse::fromEntity)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public MedicationResponse getMedicationById(@PathVariable Long id) {
        Medication medication = medicationService.getMedicationById(id);
        return MedicationResponse.fromEntity(medication);
    }

    @PostMapping
    public MedicationResponse saveMedication(@RequestBody MedicationRequest request) {
        Medication medication = medicationService.saveMedication(request);
        return MedicationResponse.fromEntity(medication);
    }

    @DeleteMapping("/{id}")
    public void deleteMedication(@PathVariable Long id) {
        medicationService.deleteMedication(id);
    }
}
