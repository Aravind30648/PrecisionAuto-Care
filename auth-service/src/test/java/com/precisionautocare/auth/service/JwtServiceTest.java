package com.precisionautocare.auth.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private static final String SECRET = "PrecisionAutoCareSecretKeyForJwtTokenGeneration123456";

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, 3600000);
    }

    @Test
    void testGenerateAndValidateToken() {
        String token = jwtService.generateToken("john_doe", "ADMIN");
        assertNotNull(token);
        assertTrue(jwtService.isTokenValid(token));
        assertEquals("john_doe", jwtService.extractUsername(token));
        assertEquals("ADMIN", jwtService.extractRole(token));
    }

    @Test
    void testInvalidToken() {
        assertFalse(jwtService.isTokenValid("invalid.jwt.token"));
        assertNull(jwtService.extractUsername("invalid.jwt.token"));
        assertNull(jwtService.extractRole("invalid.jwt.token"));
    }

    @Test
    void testExpiredToken() {
        // Expiration of -1000ms is in the past
        JwtService shortLivedJwtService = new JwtService(SECRET, -1000);
        String token = shortLivedJwtService.generateToken("expired_user", "USER");

        assertNotNull(token);
        assertFalse(jwtService.isTokenValid(token));
    }
}
