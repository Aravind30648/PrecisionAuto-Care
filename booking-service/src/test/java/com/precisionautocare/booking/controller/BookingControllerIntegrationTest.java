package com.precisionautocare.booking.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.precisionautocare.booking.client.RecordServiceClient;
import com.precisionautocare.booking.entity.Booking;
import com.precisionautocare.booking.repository.BookingRepository;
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
class BookingControllerIntegrationTest {

    private MockMvc mockMvc;

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private BookingRepository bookingRepository;

    @MockitoBean
    private RecordServiceClient recordServiceClient;

    @Autowired
    private ObjectMapper objectMapper;

    private String validToken;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();

        bookingRepository.deleteAll();

        SecretKey key = Keys.hmacShaKeyFor(
                "PrecisionAutoCareSecretKeyForJwtTokenGeneration123456".getBytes(StandardCharsets.UTF_8)
        );
        validToken = Jwts.builder()
                .subject("testuser")
                .claim("role", "USER")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 3600000))
                .signWith(key)
                .compact();
    }

    @Test
    void testUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/bookings"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void testCreateBookingSuccess() throws Exception {
        doNothing().when(recordServiceClient).createRecord(any());

        Booking booking = new Booking(1L, 2L, LocalDate.now(), "Tire Rotation", "PENDING");

        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(booking)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.serviceType").value("Tire Rotation"));
    }

    @Test
    void testCreateBookingValidationFailure() throws Exception {
        Booking invalidBooking = new Booking();

        mockMvc.perform(post("/api/bookings")
                        .header("Authorization", "Bearer " + validToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidBooking)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation Failed"));
    }

    @Test
    void testGetBookingById() throws Exception {
        Booking booking = new Booking(1L, 2L, LocalDate.now(), "Brake Service", "CONFIRMED");
        Booking saved = bookingRepository.save(booking);

        mockMvc.perform(get("/api/bookings/" + saved.getId())
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(saved.getId()))
                .andExpect(jsonPath("$.serviceType").value("Brake Service"));

        mockMvc.perform(get("/api/bookings/999999")
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNotFound());
    }

    @Test
    void testDeleteBooking() throws Exception {
        Booking booking = new Booking(1L, 2L, LocalDate.now(), "Inspection", "CONFIRMED");
        Booking saved = bookingRepository.save(booking);

        mockMvc.perform(delete("/api/bookings/" + saved.getId())
                        .header("Authorization", "Bearer " + validToken))
                .andExpect(status().isNoContent());
    }
}
