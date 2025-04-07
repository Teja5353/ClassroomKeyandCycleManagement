// src/test/java/com/example/ckcm/controller/UserControllerTest.java
package com.example.ckcm.controller;

import com.example.ckcm.entities.Role;
import com.example.ckcm.entities.User;
import com.example.ckcm.repositories.UserRepository;
import com.example.ckcm.services.JwtService;
import com.example.ckcm.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {

    @Mock
    private JwtService jwtService;

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserController userController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    void getUserDetails_Success() throws Exception {
        // Arrange
        String token = "validToken";
        String email = "user_123@example.com";
        User user = new User();
        user.setId(1L);
        user.setFirstName("John");
        user.setLastName("Doe");
        user.setEmail(email);
        user.setRole(Role.USER);

        when(jwtService.extractUsername(token)).thenReturn(email);
        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(userService.getUserdetails(token)).thenReturn(Optional.of(user));

        // Act & Assert
        mockMvc.perform(get("/user/details")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(user.getId()))
                .andExpect(jsonPath("$.firstname").value(user.getFirstName()))
                .andExpect(jsonPath("$.lastname").value(user.getLastName()))
                .andExpect(jsonPath("$.email").value(user.getEmail()))
                .andExpect(jsonPath("$.role").value(user.getRole().name()))
                .andExpect(jsonPath("$.rollNo").value("123"));

        verify(jwtService, times(1)).extractUsername(token);
        verify(userRepository, times(1)).findByEmail(email);
        verify(userService, times(1)).getUserdetails(token);
    }

    @Test
    void getUserDetails_MissingAuthHeader() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/user/details"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Missing or invalid Authorization header"));
    }
    @Test
    void updateUserRole_Success() throws Exception {
        // Arrange
        Long userId = 1L;
        User user = new User();
        user.setId(userId);
        user.setRole(Role.USER);

        Map<String, String> request = new HashMap<>();
        request.put("role", "ADMIN");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        // Act & Assert
        mockMvc.perform(put("/user/update-role/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("User role updated successfully"));

        verify(userRepository, times(1)).findById(userId);
        verify(userRepository, times(1)).save(user);
    }

    @Test
    void updateUserRole_UserNotFound() throws Exception {
        // Arrange
        Long userId = 1L;
        Map<String, String> request = new HashMap<>();
        request.put("role", "ADMIN");

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(put("/user/update-role/{userId}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"ADMIN\"}"))
                .andExpect(status().isNotFound())
                .andExpect(content().string("User not found"));

        verify(userRepository, times(1)).findById(userId);
    }


}