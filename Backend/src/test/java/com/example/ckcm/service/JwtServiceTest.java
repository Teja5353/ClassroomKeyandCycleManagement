// src/test/java/com/example/ckcm/services/JwtServiceTest.java
package com.example.ckcm.service;

import com.example.ckcm.services.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtServiceTest {

    @InjectMocks
    private JwtService jwtService;

    @Mock
    private UserDetails userDetails;

    private String token;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(userDetails.getUsername()).thenReturn("testuser");
        token = jwtService.generateToken(userDetails);
    }

    @Test
    void extractUsername_Success() {
        String username = jwtService.extractUsername(token);
        assertEquals("testuser", username);
    }

    @Test
    void generateToken_Success() {
        assertNotNull(token);
        assertTrue(token.length() > 0);
    }

    @Test
    void isTokenValid_Success() {
        assertTrue(jwtService.isTokenValid(token, userDetails));
    }

    @Test
    void extractAllClaims_Success() {
        Claims claims = jwtService.extractAllClaims(token);
        assertEquals("testuser", claims.getSubject());
    }

    @Test
    void getSignInKey_Success() {
        SecretKey key = jwtService.getSignInKey();
        assertNotNull(key);
    }
}