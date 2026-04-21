package com.duoc.backend.service.impl;

import com.duoc.backend.dto.request.AdoptionPetRequest;
import com.duoc.backend.dto.request.AdoptionRequest;
import com.duoc.backend.dto.response.AdoptionPetResponse;
import com.duoc.backend.dto.response.AdoptionResponse;
import com.duoc.backend.exception.BusinessRuleException;
import com.duoc.backend.exception.ResourceNotFoundException;
import com.duoc.backend.model.Adoption;
import com.duoc.backend.model.AdoptionPet;
import com.duoc.backend.model.AdoptionStatus;
import com.duoc.backend.repository.AdoptionPetRepository;
import com.duoc.backend.repository.AdoptionRepository;
import com.duoc.backend.service.AdoptionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.util.List;

@Service
public class AdoptionServiceImpl implements AdoptionService {

    private final AdoptionPetRepository adoptionPetRepository;
    private final AdoptionRepository adoptionRepository;

    public AdoptionServiceImpl(AdoptionPetRepository adoptionPetRepository, AdoptionRepository adoptionRepository) {
        this.adoptionPetRepository = adoptionPetRepository;
        this.adoptionRepository = adoptionRepository;
    }

    @Override
    public List<AdoptionPetResponse> getAvailablePets(String species, String location, String gender, Integer age) {
        return adoptionPetRepository.searchCatalog(species, location, gender, age, AdoptionStatus.AVAILABLE)
                .stream()
                .map(AdoptionPetResponse::fromEntity)
                .toList();
    }

    @Override
    public List<AdoptionPetResponse> getAllPets() {
        return adoptionPetRepository.findAllByOrderByNameAsc()
                .stream()
                .map(AdoptionPetResponse::fromEntity)
                .toList();
    }

    @Override
    public AdoptionPetResponse getPetById(Long id) {
        return AdoptionPetResponse.fromEntity(getPetEntity(id));
    }

    @Override
    @Transactional
    public AdoptionPetResponse createPet(AdoptionPetRequest request) {
        AdoptionPet pet = new AdoptionPet();
        applyPetData(pet, request, false);
        return AdoptionPetResponse.fromEntity(adoptionPetRepository.save(pet));
    }

    @Override
    @Transactional
    public AdoptionPetResponse updatePet(Long id, AdoptionPetRequest request) {
        AdoptionPet pet = getPetEntity(id);
        boolean alreadyAdopted = adoptionRepository.findByPetId(id).isPresent();
        applyPetData(pet, request, alreadyAdopted);
        return AdoptionPetResponse.fromEntity(adoptionPetRepository.save(pet));
    }

    @Override
    @Transactional
    public void deletePet(Long id) {
        if (adoptionRepository.findByPetId(id).isPresent()) {
            throw new BusinessRuleException("No se puede eliminar la mascota porque ya tiene un registro de adopcion");
        }

        if (!adoptionPetRepository.existsById(id)) {
            throw new ResourceNotFoundException("Mascota en adopcion no encontrada con id " + id);
        }

        adoptionPetRepository.deleteById(id);
    }

    @Override
    @Transactional
    public AdoptionResponse registerAdoption(Long petId, AdoptionRequest request) {
        AdoptionPet pet = getPetEntity(petId);

        if (adoptionRepository.findByPetId(petId).isPresent()) {
            throw new BusinessRuleException("La mascota ya tiene un registro de adopcion");
        }

        if (pet.getStatus() != AdoptionStatus.AVAILABLE) {
            throw new BusinessRuleException("Solo las mascotas disponibles pueden ser adoptadas");
        }

        Adoption adoption = new Adoption();
        adoption.setPet(pet);
        adoption.setAdopterName(requireText(request.getAdopterName(), "El nombre del adoptante es obligatorio"));
        adoption.setAdopterEmail(validateEmail(request.getAdopterEmail()));
        adoption.setAdopterPhone(requireText(request.getAdopterPhone(), "El telefono del adoptante es obligatorio"));
        adoption.setAdopterAddress(normalizeOptionalText(request.getAdopterAddress()));
        adoption.setNotes(normalizeOptionalText(request.getNotes()));
        adoption.setAdoptionDate(request.getAdoptionDate() != null ? request.getAdoptionDate() : LocalDate.now());

        pet.setStatus(AdoptionStatus.ADOPTED);
        adoptionPetRepository.save(pet);

        return AdoptionResponse.fromEntity(adoptionRepository.save(adoption));
    }

    @Override
    public List<AdoptionResponse> getAllAdoptions() {
        return adoptionRepository.findAllByOrderByAdoptionDateDescIdDesc()
                .stream()
                .map(AdoptionResponse::fromEntity)
                .toList();
    }

    @Override
    public AdoptionResponse getAdoptionById(Long id) {
        Adoption adoption = adoptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Registro de adopcion no encontrado con id " + id));
        return AdoptionResponse.fromEntity(adoption);
    }

    private AdoptionPet getPetEntity(Long id) {
        return adoptionPetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Mascota en adopcion no encontrada con id " + id));
    }

    private void applyPetData(AdoptionPet pet, AdoptionPetRequest request, boolean alreadyAdopted) {
        pet.setName(requireText(request.getName(), "El nombre de la mascota es obligatorio"));
        pet.setSpecies(requireText(request.getSpecies(), "La especie es obligatoria"));
        pet.setBreed(requireText(request.getBreed(), "La raza es obligatoria"));
        pet.setAge(validateAge(request.getAge()));
        pet.setGender(requireText(request.getGender(), "El genero es obligatorio"));
        pet.setLocation(requireText(request.getLocation(), "La ubicacion es obligatoria"));
        pet.setPhotoUrl(normalizeOptionalText(request.getPhotoUrl()));

        AdoptionStatus requestedStatus = request.getStatus() != null ? request.getStatus() : AdoptionStatus.AVAILABLE;

        if (alreadyAdopted) {
            if (requestedStatus != AdoptionStatus.ADOPTED) {
                throw new BusinessRuleException("Una mascota adoptada no puede volver a otro estado");
            }
            pet.setStatus(AdoptionStatus.ADOPTED);
            return;
        }

        if (requestedStatus == AdoptionStatus.ADOPTED) {
            throw new BusinessRuleException("Usa el registro de adopcion para marcar una mascota como adoptada");
        }

        pet.setStatus(requestedStatus);
    }

    private Integer validateAge(Integer age) {
        if (age == null || age < 0) {
            throw new BusinessRuleException("La edad debe ser cero o mayor");
        }
        return age;
    }

    private String validateEmail(String email) {
        String normalized = requireText(email, "El correo del adoptante es obligatorio");
        if (!normalized.contains("@")) {
            throw new BusinessRuleException("El correo del adoptante debe ser valido");
        }
        return normalized;
    }

    private String requireText(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new BusinessRuleException(message);
        }
        return value.trim();
    }

    private String normalizeOptionalText(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
