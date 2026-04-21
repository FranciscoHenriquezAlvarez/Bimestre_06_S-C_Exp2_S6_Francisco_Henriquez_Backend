package com.duoc.backend.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class DtoEndpointIntegrationTest extends IntegrationTestSupport {

    @Test
    void patientCareAndMedicationEndpointsUseCompatibleDtoJson() throws Exception {
        String bearerToken = loginAndGetBearerToken();
        String suffix = String.valueOf(System.nanoTime());

        Long patientId = createPatient(bearerToken, suffix);

        mockMvc.perform(get("/patient/{id}", patientId)
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(patientId))
                .andExpect(jsonPath("$.name").value("Paciente-" + suffix))
                .andExpect(jsonPath("$.species").value("Perro"))
                .andExpect(jsonPath("$.breed").value("Mestizo"))
                .andExpect(jsonPath("$.age").value(5))
                .andExpect(jsonPath("$.owner").value("Dueno-" + suffix));

        mockMvc.perform(post("/care")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Control DTO " + suffix,
                                "cost", 12990.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Control DTO " + suffix))
                .andExpect(jsonPath("$.cost").value(12990.0));

        mockMvc.perform(post("/medication")
                        .header("Authorization", bearerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Medicamento DTO " + suffix,
                                "cost", 8990.0))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Medicamento DTO " + suffix))
                .andExpect(jsonPath("$.cost").value(8990.0));
    }
}
