package com.precisionautocare.record.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.precisionautocare.record.client.BillingServiceClient;
import com.precisionautocare.record.entity.ServiceRecord;
import com.precisionautocare.record.repository.ServiceRecordRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Date;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ServiceRecordControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ServiceRecordRepository serviceRecordRepository;

    @MockitoBean
    private BillingServiceClient billingServiceClient;

    @Autowired
    private ObjectMapper objectMapper;

    private String validToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        serviceRecordRepository.deleteAll();

        SecretKey key = Keys.hmacShaKeyFor(
                "PrecisionAutoCareSecretKeyForJwtTokenGeneration123456".getBytes(StandardCharsets.UTF_8)
        );
        validToken = Jwts.builder()
                .subject("technician_user")
                .claim("role", "TECHNICIAN")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    @Test
    void testUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/records"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreateRecordSuccess() throws Exception {
        doNothing().when(billingServiceClient).createInvoice(any());

        ServiceRecord record = new ServiceRecord(15L, 25L, LocalDate.now(), "Wheel Alignment", "Dave");

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(record)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.technicianName").value("Dave"))
                .andExpect(jsonPath("$.serviceDetails").value("Wheel Alignment"));
    }

    @Test
    void testCreateRecordValidationFailure() throws Exception {
        ServiceRecord invalid = new ServiceRecord();

        mockMvc.perform(post("/api/records")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void testGetRecordById() throws Exception {
        ServiceRecord record = new ServiceRecord(15L, 25L, LocalDate.now(), "Transmission Flush", "Dave");
        ServiceRecord saved = serviceRecordRepository.save(record);

        mockMvc.perform(get("/api/records/" + saved.getId())
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.serviceDetails").value("Transmission Flush"));

        mockMvc.perform(get("/api/records/99999")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteRecord() throws Exception {
        ServiceRecord record = new ServiceRecord(15L, 25L, LocalDate.now(), "Battery Check", "Dave");
        ServiceRecord saved = serviceRecordRepository.save(record);

        mockMvc.perform(delete("/api/records/" + saved.getId())
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNoContent());
    }
}
