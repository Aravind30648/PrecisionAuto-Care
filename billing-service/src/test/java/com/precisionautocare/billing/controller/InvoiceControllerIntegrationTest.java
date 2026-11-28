package com.precisionautocare.billing.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.precisionautocare.billing.entity.Invoice;
import com.precisionautocare.billing.repository.InvoiceRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Date;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class InvoiceControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String validToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        invoiceRepository.deleteAll();

        SecretKey key = Keys.hmacShaKeyFor(
                "PrecisionAutoCareSecretKeyForJwtTokenGeneration123456".getBytes(StandardCharsets.UTF_8)
        );
        validToken = Jwts.builder()
                .subject("finance_admin")
                .claim("role", "ACCOUNTANT")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    @Test
    void testUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/billing"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreateInvoiceSuccess() throws Exception {
        Invoice invoice = new Invoice(100L, 200L, BigDecimal.valueOf(2500.00), null, null);

        mockMvc.perform(post("/api/billing")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invoice)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("UNPAID"))
                .andExpect(jsonPath("$.amount").value(2500.00));
    }

    @Test
    void testCreateInvoiceValidationFailure() throws Exception {
        Invoice invalid = new Invoice();

        mockMvc.perform(post("/api/billing")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void testGetInvoiceById() throws Exception {
        Invoice invoice = new Invoice(100L, 200L, BigDecimal.valueOf(1200.00), LocalDate.now(), "PAID");
        Invoice saved = invoiceRepository.save(invoice);

        mockMvc.perform(get("/api/billing/" + saved.getId())
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.amount").value(1200.00));

        mockMvc.perform(get("/api/billing/88888")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteInvoice() throws Exception {
        Invoice invoice = new Invoice(100L, 200L, BigDecimal.valueOf(500.00), LocalDate.now(), "UNPAID");
        Invoice saved = invoiceRepository.save(invoice);

        mockMvc.perform(delete("/api/billing/" + saved.getId())
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNoContent());
    }
}
