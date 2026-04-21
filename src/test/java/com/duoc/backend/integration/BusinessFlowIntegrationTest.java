package com.duoc.backend.integration;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class BusinessFlowIntegrationTest extends IntegrationTestSupport {

    @Test
    void debeCrearPacienteCitaFacturaYConsultarFacturasPorCita() throws Exception {
        String bearerToken = loginAndGetBearerToken();
        String suffix = String.valueOf(System.nanoTime());

        Long patientId = createPatient(bearerToken, suffix);
        Long appointmentId = createAppointment(bearerToken, patientId, suffix);
        Long invoiceId = createInvoice(bearerToken, appointmentId);

        MvcResult result = mockMvc.perform(get("/invoice/appointment/{appointmentId}", appointmentId)
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode invoices = objectMapper.readTree(result.getResponse().getContentAsString());
        assertThat(invoices).hasSize(1);
        assertThat(invoices.get(0).get("id").asLong()).isEqualTo(invoiceId);
        assertThat(invoices.get(0).get("appointmentId").asLong()).isEqualTo(appointmentId);
        assertThat(invoices.get(0).get("patientId").asLong()).isEqualTo(patientId);
        assertThat(invoices.get(0).get("totalCost").asDouble()).isPositive();
    }
}
