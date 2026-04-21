package com.duoc.backend.repository;

import com.duoc.backend.model.Adoption;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AdoptionRepository extends JpaRepository<Adoption, Long> {
    Optional<Adoption> findByPetId(Long petId);

    List<Adoption> findAllByOrderByAdoptionDateDescIdDesc();
}
