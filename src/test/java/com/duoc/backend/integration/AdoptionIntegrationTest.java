package com.duoc.backend.integration;

import com.duoc.backend.model.AdoptionPet;
import com.duoc.backend.model.AdoptionStatus;
import com.duoc.backend.repository.AdoptionPetRepository;
import com.duoc.backend.repository.AdoptionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AdoptionIntegrationTest extends IntegrationTestSupport {

    @Autowired
    private AdoptionPetRepository adoptionPetRepository;

    @Autowired
    private AdoptionRepository adoptionRepository;

    private Long availablePetId;

    @BeforeEach
    void setUp() {
        adoptionRepository.deleteAll();
        adoptionPetRepository.deleteAll();

        AdoptionPet luna = adoptionPetRepository.save(buildPet("Luna", "Perro", "Mestizo", 3, "Hembra",
                "Santiago Centro", AdoptionStatus.AVAILABLE));
        adoptionPetRepository.save(buildPet("Milo", "Gato", "Siames", 2, "Macho",
                "Providencia", AdoptionStatus.AVAILABLE));
        adoptionPetRepository.save(buildPet("Nina", "Perro", "Poodle", 4, "Hembra",
                "La Florida", AdoptionStatus.ADOPTED));
        adoptionPetRepository.save(buildPet("Toby", "Perro", "Beagle", 1, "Macho",
                "Maipu", AdoptionStatus.UNAVAILABLE));

        availablePetId = luna.getId();
    }

    @Test
    void publicCatalogReturnsOnlyAvailablePetsWithoutToken() throws Exception {
        mockMvc.perform(get("/adoption/pets").param("species", "Perro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Luna"))
                .andExpect(jsonPath("$[*].status", not(hasItem("ADOPTED"))))
                .andExpect(jsonPath("$[*].status", not(hasItem("UNAVAILABLE"))));
    }

    @Test
    void publicCatalogRejectsInvalidAgeWithSpanishMessage() throws Exception {
        mockMvc.perform(get("/adoption/pets").param("age", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Solicitud incorrecta"))
                .andExpect(jsonPath("$.message").value("El filtro de edad debe ser numerico"));
    }

    @Test
    void managementEndpointsRequireToken() throws Exception {
        mockMvc.perform(get("/adoption/pets/manage"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/adoption/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Kira",
                                  "species": "Perro",
                                  "breed": "Mestizo",
                                  "age": 2,
                                  "gender": "Hembra",
                                  "location": "Nunoa",
                                  "status": "AVAILABLE",
                                  "photoUrl": "https://img/kira"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedAdoptionRegistrationCreatesRecordAndUpdatesCatalog() throws Exception {
        String bearerToken = loginAndGetBearerToken();

        mockMvc.perform(post("/adoption/pets/{id}/adoptions", availablePetId)
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "adopterName": "Maria Tester",
                                  "adopterEmail": "maria@test.cl",
                                  "adopterPhone": "+56912345678",
                                  "adopterAddress": "Providencia",
                                  "notes": "Adopcion desde prueba"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.petId").value(availablePetId))
                .andExpect(jsonPath("$.adopterName").value("Maria Tester"));

        mockMvc.perform(get("/adoption/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[*].name", not(hasItem("Luna"))));

        mockMvc.perform(get("/adoption/records")
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].petName").value("Luna"));
    }

    private AdoptionPet buildPet(String name, String species, String breed, int age, String gender,
                                 String location, AdoptionStatus status) {
        AdoptionPet pet = new AdoptionPet();
        pet.setName(name);
        pet.setSpecies(species);
        pet.setBreed(breed);
        pet.setAge(age);
        pet.setGender(gender);
        pet.setLocation(location);
        pet.setStatus(status);
        pet.setPhotoUrl("https://img/" + name.toLowerCase());
        return pet;
    }
}
