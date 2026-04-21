package com.duoc.backend.integration;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthenticationIntegrationTest extends IntegrationTestSupport {

    @Test
    void loginDebeResponderConTokenYFormatoEsperado() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "1234"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.type").value("Bearer"))
                .andExpect(jsonPath("$.username").value("admin"));
    }

    @Test
    void loginDebeFallarConCredencialesInvalidas() throws Exception {
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "admin",
                                "password", "xxxx"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("No autorizado"))
                .andExpect(jsonPath("$.message").value("Credenciales invalidas"));
    }

    @Test
    void rutaPrivadaDebeFallarSinToken() throws Exception {
        mockMvc.perform(get("/patient"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("No autorizado"))
                .andExpect(jsonPath("$.message").value("Debes iniciar sesion para acceder a este recurso"));
    }

    @Test
    void rutaPrivadaDebeResponderConTokenValido() throws Exception {
        String bearerToken = loginAndGetBearerToken();

        mockMvc.perform(get("/patient").header("Authorization", bearerToken))
                .andExpect(status().isOk());
    }

    @Test
    void rutaPrivadaDebeRechazarTokenAlterado() throws Exception {
        String bearerToken = loginAndGetBearerToken() + "alterado";

        MvcResult result = mockMvc.perform(get("/patient").header("Authorization", bearerToken))
                .andExpect(status().isUnauthorized())
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(body.get("error").asString()).isEqualTo("No autorizado");
        assertThat(body.get("message").asString()).contains("Token JWT invalido");
    }
}
