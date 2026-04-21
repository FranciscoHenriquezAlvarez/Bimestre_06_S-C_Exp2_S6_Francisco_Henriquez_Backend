package com.duoc.backend.integration;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MvcResult;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.MediaType.APPLICATION_PDF;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class InvoicePdfIntegrationTest extends IntegrationTestSupport {

    @Test
    void debeGenerarPdfDeFactura() throws Exception {
        String bearerToken = loginAndGetBearerToken();
        String suffix = String.valueOf(System.nanoTime());

        Long patientId = createPatient(bearerToken, suffix);
        Long appointmentId = createAppointment(bearerToken, patientId, suffix);
        Long invoiceId = createInvoice(bearerToken, appointmentId);

        MvcResult result = mockMvc.perform(get("/invoice/pdf/{id}", invoiceId)
                        .header("Authorization", bearerToken))
                .andExpect(status().isOk())
                .andExpect(content().contentType(APPLICATION_PDF))
                .andReturn();

        byte[] pdfBytes = result.getResponse().getContentAsByteArray();
        assertThat(pdfBytes).isNotEmpty();
        assertThat(new String(pdfBytes, 0, 4)).isEqualTo("%PDF");
    }
}
