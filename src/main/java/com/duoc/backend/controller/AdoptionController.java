package com.duoc.backend.controller;

import com.duoc.backend.dto.request.AdoptionPetRequest;
import com.duoc.backend.dto.request.AdoptionRequest;
import com.duoc.backend.dto.response.AdoptionPetResponse;
import com.duoc.backend.dto.response.AdoptionResponse;
import com.duoc.backend.service.AdoptionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/adoption")
public class AdoptionController {

    private final AdoptionService adoptionService;

    public AdoptionController(AdoptionService adoptionService) {
        this.adoptionService = adoptionService;
    }

    // Se deja publico el catalogo de adopcion.
    @GetMapping("/pets")
    public List<AdoptionPetResponse> getAvailablePets(@RequestParam(required = false) String species,
                                                      @RequestParam(required = false) String location,
                                                      @RequestParam(required = false) String gender,
                                                      @RequestParam(required = false) String age) {
        return adoptionService.getAvailablePets(
                normalizeTextFilter(species),
                normalizeTextFilter(location),
                normalizeGenderFilter(gender),
                normalizeAgeFilter(age)
        );
    }

    @GetMapping("/pets/manage")
    public List<AdoptionPetResponse> getAllPets() {
        return adoptionService.getAllPets();
    }

    @GetMapping("/pets/manage/{id:\\d+}")
    public AdoptionPetResponse getPetById(@PathVariable Long id) {
        return adoptionService.getPetById(id);
    }

    @PostMapping("/pets")
    public ResponseEntity<AdoptionPetResponse> createPet(@RequestBody AdoptionPetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adoptionService.createPet(request));
    }

    @PutMapping("/pets/{id:\\d+}")
    public AdoptionPetResponse updatePet(@PathVariable Long id, @RequestBody AdoptionPetRequest request) {
        return adoptionService.updatePet(id, request);
    }

    @DeleteMapping("/pets/{id:\\d+}")
    public ResponseEntity<Void> deletePet(@PathVariable Long id) {
        adoptionService.deletePet(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/pets/{id:\\d+}/adoptions")
    public ResponseEntity<AdoptionResponse> registerAdoption(@PathVariable Long id,
                                                             @RequestBody AdoptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(adoptionService.registerAdoption(id, request));
    }

    @GetMapping("/records")
    public List<AdoptionResponse> getAllAdoptions() {
        return adoptionService.getAllAdoptions();
    }

    @GetMapping("/records/{id:\\d+}")
    public AdoptionResponse getAdoptionById(@PathVariable Long id) {
        return adoptionService.getAdoptionById(id);
    }

    private String normalizeTextFilter(String value) {
        if (value == null) {
            return null;
        }

        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    private String normalizeGenderFilter(String value) {
        String normalized = normalizeTextFilter(value);
        if (normalized == null || "all".equalsIgnoreCase(normalized) || "todos".equalsIgnoreCase(normalized)) {
            return null;
        }

        return normalized;
    }

    private Integer normalizeAgeFilter(String value) {
        String normalized = normalizeTextFilter(value);
        if (normalized == null) {
            return null;
        }

        try {
            return Integer.valueOf(normalized);
        } catch (NumberFormatException ex) {
            // Mensaje visible en la respuesta 400 cuando el filtro llega con formato incorrecto.
            throw new IllegalArgumentException("El filtro de edad debe ser numerico");
        }
    }
}
