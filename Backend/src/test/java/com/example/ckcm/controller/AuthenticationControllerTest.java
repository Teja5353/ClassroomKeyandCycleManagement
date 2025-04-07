// src/test/java/com/example/ckcm/controller/AuthenticationControllerTest.java
package com.example.ckcm.controller;

import com.example.ckcm.auth.AuthenticationRequest;
import com.example.ckcm.auth.AuthenticationResponse;
import com.example.ckcm.entities.Role;
import com.example.ckcm.services.AuthenticationService;
import com.example.ckcm.services.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthenticationControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthenticationController authenticationController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(authenticationController).build();
    }

    @Test
    void authenticate_Success() throws Exception {
        // Arrange
        AuthenticationRequest request = new AuthenticationRequest("test@example.com", "password");
        AuthenticationResponse authResponse = new AuthenticationResponse("token123", Role.USER,"test@example.com");

        when(authenticationService.authenticate(any(AuthenticationRequest.class))).thenReturn(authResponse);

        Map<String, String> response = new HashMap<>();
        response.put("token", "token123");
        response.put("role", "USER");

        // Act & Assert
        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"test@example.com\", \"password\":\"password\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("token123"))
                .andExpect(jsonPath("$.role").value("USER"));

        verify(authenticationService, times(1)).authenticate(any(AuthenticationRequest.class));
    }

    @Test
    void authenticate_InvalidCredentials() throws Exception {
        // Arrange
        AuthenticationRequest request = new AuthenticationRequest("test@example.com", "wrongpassword");

        when(authenticationService.authenticate(any(AuthenticationRequest.class))).thenThrow(new RuntimeException("Invalid credentials"));

        // Act & Assert
        mockMvc.perform(post("/auth/authenticate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"test@example.com\", \"password\":\"wrongpassword\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid credentials"));

        verify(authenticationService, times(1)).authenticate(any(AuthenticationRequest.class));
    }
}