package com.duoc.backend.service;

import com.duoc.backend.dto.request.AdoptionPetRequest;
import com.duoc.backend.dto.request.AdoptionRequest;
import com.duoc.backend.dto.response.AdoptionPetResponse;
import com.duoc.backend.dto.response.AdoptionResponse;

import java.util.List;

public interface AdoptionService {
    List<AdoptionPetResponse> getAvailablePets(String species, String location, String gender, Integer age);

    List<AdoptionPetResponse> getAllPets();

    AdoptionPetResponse getPetById(Long id);

    AdoptionPetResponse createPet(AdoptionPetRequest request);

    AdoptionPetResponse updatePet(Long id, AdoptionPetRequest request);

    void deletePet(Long id);

    AdoptionResponse registerAdoption(Long petId, AdoptionRequest request);

    List<AdoptionResponse> getAllAdoptions();

    AdoptionResponse getAdoptionById(Long id);
}
