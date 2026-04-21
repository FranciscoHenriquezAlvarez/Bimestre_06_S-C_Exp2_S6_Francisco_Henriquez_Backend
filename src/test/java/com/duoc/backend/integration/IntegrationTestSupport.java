package com.duoc.backend.integration;

import com.duoc.backend.model.Care;
import com.duoc.backend.model.Medication;
import com.duoc.backend.repository.CareRepository;
import com.duoc.backend.repository.MedicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class IntegrationTestSupport {

    @Autowired
    protected MockMvc mockMvc;

    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    private CareRepository careRepository;

    @Autowired
    private MedicationRepository medicationRepository;

    protected String loginAndGetBearerToken() throws Exception {
        MvcResult loginResult = mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "1234"))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = objectMapper.readTree(loginResult.getResponse().getContentAsString());
        return "Bearer " + body.get("token").asString();
    }

    protected Long createPatient(String bearerToken, String suffix) throws Exception {
        MvcResult result = mockMvc.perform(post("/patient")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Paciente-" + suffix,
                                "species", "Perro",
                                "breed", "Mestizo",
                                "age", 5,
                                "owner", "Dueno-" + suffix))))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    protected Long createAppointment(String bearerToken, Long patientId, String suffix) throws Exception {
        MvcResult result = mockMvc.perform(post("/appointment")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "patientId", patientId,
                                "date", "2026-04-19",
                                "time", "10:30:00",
                                "reason", "Control " + suffix,
                                "veterinarian", "Dr. Spring"))))
                .andExpect(status().isOk())
                .andReturn();

        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }

    protected Long createInvoice(String bearerToken, Long appointmentId) throws Exception {
        Care care = careRepository.findAll().stream().findFirst().orElseThrow();
        Medication medication = medicationRepository.findAll().stream().findFirst().orElseThrow();

        MvcResult result = mockMvc.perform(post("/invoice/appointment/{appointmentId}", appointmentId)
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "careIds", new Long[]{care.getId()},
                                "medicationIds", new Long[]{medication.getId()}))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.get("totalCost").asDouble()).isPositive();
        return body.get("id").asLong();
    }

    protected MvcResult getPatients(String bearerToken) throws Exception {
        return mockMvc.perform(get("/patient")
                        .header("Authorization", bearerToken))
                .andReturn();
    }
}
