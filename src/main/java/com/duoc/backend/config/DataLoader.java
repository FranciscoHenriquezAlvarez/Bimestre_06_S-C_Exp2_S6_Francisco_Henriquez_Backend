package com.duoc.backend.config;

import com.duoc.backend.model.Adoption;
import com.duoc.backend.model.AdoptionPet;
import com.duoc.backend.model.AdoptionStatus;
import com.duoc.backend.model.Care;
import com.duoc.backend.model.Medication;
import com.duoc.backend.model.Patient;
import com.duoc.backend.model.User;
import com.duoc.backend.repository.AdoptionPetRepository;
import com.duoc.backend.repository.AdoptionRepository;
import com.duoc.backend.repository.CareRepository;
import com.duoc.backend.repository.MedicationRepository;
import com.duoc.backend.repository.PatientRepository;
import com.duoc.backend.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final AdoptionPetRepository adoptionPetRepository;
    private final AdoptionRepository adoptionRepository;
    private final CareRepository careRepository;
    private final MedicationRepository medicationRepository;
    private final PatientRepository patientRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository,
                      AdoptionPetRepository adoptionPetRepository,
                      AdoptionRepository adoptionRepository,
                      CareRepository careRepository,
                      MedicationRepository medicationRepository,
                      PatientRepository patientRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.adoptionPetRepository = adoptionPetRepository;
        this.adoptionRepository = adoptionRepository;
        this.careRepository = careRepository;
        this.medicationRepository = medicationRepository;
        this.patientRepository = patientRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        // Se agrega el usuario de admin para que quede disponible en pruebas de login sin carga manual
        ensureUser("admin", "1234", "admin@test.cl");
        // Se agrega el usuario de recepcion
        ensureUser("recepcion1", "1234", "recepcion1@test.cl");
        // Se agrega el usuario veterinario
        ensureUser("vet1", "1234", "vet1@test.cl");

        // Se agregan datos al modulo de adopcion
        if (adoptionPetRepository.count() == 0) {
            AdoptionPet luna = buildAdoptionPet("Luna", "Perro", "Mestizo", 3, "Hembra",
                    "Santiago Centro", AdoptionStatus.AVAILABLE, "https://placehold.co/600x400?text=Luna");
            AdoptionPet milo = buildAdoptionPet("Milo", "Gato", "Siames", 2, "Macho",
                    "Providencia", AdoptionStatus.AVAILABLE, "https://placehold.co/600x400?text=Milo");
            AdoptionPet nina = buildAdoptionPet("Nina", "Perro", "Poodle", 4, "Hembra",
                    "La Florida", AdoptionStatus.ADOPTED, "https://placehold.co/600x400?text=Nina");
            AdoptionPet toby = buildAdoptionPet("Toby", "Perro", "Beagle", 1, "Macho",
                    "Maipu", AdoptionStatus.UNAVAILABLE, "https://placehold.co/600x400?text=Toby");

            adoptionPetRepository.save(luna);
            adoptionPetRepository.save(milo);
            AdoptionPet adoptedPet = adoptionPetRepository.save(nina);
            adoptionPetRepository.save(toby);

            Adoption adoption = new Adoption();
            adoption.setPet(adoptedPet);
            adoption.setAdopterName("Adoptante");
            adoption.setAdopterEmail("test@test.cl");
            adoption.setAdopterPhone("+56911111111");
            adoption.setAdopterAddress("La Florida");
            adoption.setNotes("Cargado desde catalogo inicial de adopcion");
            adoption.setAdoptionDate(LocalDate.now().minusDays(10));
            adoptionRepository.save(adoption);

            System.out.println("Catalogo inicial de adopcion creado");
        }

        // Crear servicios (cares)
        if (careRepository.count() == 0) {
            Care consulta = new Care();
            consulta.setName("Consulta general");
            consulta.setCost(15000.0);
            careRepository.save(consulta);

            Care vacuna = new Care();
            vacuna.setName("Vacunación");
            vacuna.setCost(25000.0);
            careRepository.save(vacuna);

            Care cirugia = new Care();
            cirugia.setName("Cirugía menor");
            cirugia.setCost(80000.0);
            careRepository.save(cirugia);

            System.out.println("✅ Servicios creados (3)");
        }

        // Crear medicamentos
        if (medicationRepository.count() == 0) {
            Medication antiparasitario = new Medication();
            antiparasitario.setName("Antiparasitario oral");
            antiparasitario.setCost(12000.0);
            medicationRepository.save(antiparasitario);

            Medication antibiotico = new Medication();
            antibiotico.setName("Antibiótico inyectable");
            antibiotico.setCost(18000.0);
            medicationRepository.save(antibiotico);

            Medication analgesico = new Medication();
            analgesico.setName("Analgésico");
            analgesico.setCost(8000.0);
            medicationRepository.save(analgesico);

            System.out.println("✅ Medicamentos creados (3)");
        }

        // PACIENTES (mascotas)
        if (patientRepository.count() == 0) {
            Patient p1 = new Patient();
            p1.setName("Firulais");
            p1.setSpecies("Perro");
            p1.setBreed("Labrador");
            p1.setAge(3);
            p1.setOwner("Carlos Pérez");
            patientRepository.save(p1);

            Patient p2 = new Patient();
            p2.setName("Michi");
            p2.setSpecies("Gato");
            p2.setBreed("Siamés");
            p2.setAge(2);
            p2.setOwner("Ana Gómez");
            patientRepository.save(p2);

            Patient p3 = new Patient();
            p3.setName("Luna");
            p3.setSpecies("Perro");
            p3.setBreed("Beagle");
            p3.setAge(4);
            p3.setOwner("Luis Rodríguez");
            patientRepository.save(p3);

            System.out.println("✅ Pacientes creados (3)");
        } else {
            System.out.println("ℹ️ Ya existen pacientes en la BD. No se crearon nuevos.");
        }
    }

    private AdoptionPet buildAdoptionPet(String name, String species, String breed, int age, String gender,
                                         String location, AdoptionStatus status, String photoUrl) {
        AdoptionPet pet = new AdoptionPet();
        pet.setName(name);
        pet.setSpecies(species);
        pet.setBreed(breed);
        pet.setAge(age);
        pet.setGender(gender);
        pet.setLocation(location);
        pet.setStatus(status);
        pet.setPhotoUrl(photoUrl);
        return pet;
    }

    // Metodo para centraliza la carga de usuarios para reutilizar el PasswordEncoder real del proyecto y evitar duplicados por username.
    private void ensureUser(String username, String rawPassword, String email) {
        User user = userRepository.findByUsername(username);

        if (user == null) {
            // Si el usuario no existe se crea con la clave codificada para mantener compatibilidad con Spring Security y JWT.
            User newUser = new User();
            newUser.setUsername(username);
            newUser.setEmail(email);
            newUser.setPassword(passwordEncoder.encode(rawPassword));
            userRepository.save(newUser);
            System.out.println("Usuario inicial creado: " + username);
            return;
        }

        boolean updated = false;

        if (!email.equals(user.getEmail())) {
            // Si el username ya existe se ajusta el email esperado para dejar cargados los datos pedidos sin crear un registro duplicado.
            user.setEmail(email);
            updated = true;
        }

        if (user.getPassword() == null || !passwordEncoder.matches(rawPassword, user.getPassword())) {
            // Si la clave no coincide se vuelve a codificar con PasswordEncoder para asegurar que el login funcione con las credenciales requeridas.
            user.setPassword(passwordEncoder.encode(rawPassword));
            updated = true;
        }

        if (updated) {
            // Solo se guarda si hubo cambios para evitar escrituras innecesarias y mantener la carga inicial sin duplicados al reiniciar la aplicacion
            userRepository.save(user);
            System.out.println("Usuario inicial actualizado: " + username);
        } else {
            System.out.println("Usuario inicial ya disponible: " + username);
        }
    }
}
