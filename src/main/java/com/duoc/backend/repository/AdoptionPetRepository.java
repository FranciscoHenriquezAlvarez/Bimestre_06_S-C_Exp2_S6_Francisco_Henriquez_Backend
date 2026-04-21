package com.duoc.backend.repository;

import com.duoc.backend.model.AdoptionPet;
import com.duoc.backend.model.AdoptionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AdoptionPetRepository extends JpaRepository<AdoptionPet, Long> {

    @Query("""
            SELECT p
            FROM AdoptionPet p
            WHERE p.status = :status
              AND (:species IS NULL OR LOWER(p.species) LIKE LOWER(CONCAT('%', :species, '%')))
              AND (:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:gender IS NULL OR LOWER(p.gender) = LOWER(:gender))
              AND (:age IS NULL OR p.age = :age)
            ORDER BY p.name ASC
            """)
    List<AdoptionPet> searchCatalog(@Param("species") String species,
                                    @Param("location") String location,
                                    @Param("gender") String gender,
                                    @Param("age") Integer age,
                                    @Param("status") AdoptionStatus status);

    List<AdoptionPet> findAllByOrderByNameAsc();

    long countByStatus(AdoptionStatus status);
}
