package com.example.demo.security;

import com.example.demo.JwtService;
import com.example.demo.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private JwtService jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret",
                "my-super-secret-key-for-jwt-signing-must-be-at-least-32-bytes-long");
        ReflectionTestUtils.setField(jwtService, "expiration", 3600000L);

        user = new User();
        user.setUsername("admin");
        user.setPassword("admin");
        user.setRole("ADMIN");
    }

    @Test
    void generateAndValidateToken() {
        String token = jwtService.generateToken(user);
        assertNotNull(token);
        assertEquals("admin", jwtService.extractUsername(token));
        assertTrue(jwtService.isValid(token));
    }

    @Test
    void invalidTokenIsNotValid() {
        assertFalse(jwtService.isValid("invalid.token.here"));
    }
}