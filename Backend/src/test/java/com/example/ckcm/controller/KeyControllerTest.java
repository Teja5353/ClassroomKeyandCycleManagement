// src/test/java/com/example/ckcm/controller/KeyControllerTest.java
package com.example.ckcm.controller;

import com.example.ckcm.entities.Key;
import com.example.ckcm.entities.KeyBorrow;
import com.example.ckcm.repositories.KeyBorrowRepository;
import com.example.ckcm.repositories.KeyRepository;
import com.example.ckcm.services.KeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class KeyControllerTest {

    @Mock
    private KeyRepository keyRepository;

    @Mock
    private KeyService keyService;

    @Mock
    private KeyBorrowRepository keyBorrowRepository;

    @InjectMocks
    private KeyController keyController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(keyController).build();
    }

    @Test
    void registerKey_Success() throws Exception {
        // Arrange
        String keyId = "123";
        String location = "location1";
        Key key = new Key();
        key.setKeyId(keyId);
        key.setLocation(location);

        when(keyService.registerKey(keyId, location)).thenReturn(key);

        // Act & Assert
        mockMvc.perform(post("/keys/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"123\", \"location\":\"location1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keyId").value(keyId))
                .andExpect(jsonPath("$.location").value(location));
    }

    @Test
    void registerKey_KeyAlreadyExists() throws Exception {
        // Arrange
        String keyId = "123";
        String location = "location1";

        when(keyService.registerKey(keyId, location)).thenThrow(new RuntimeException("Key already exists"));

        // Act & Assert
        mockMvc.perform(post("/keys/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"123\", \"location\":\"location1\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Key already exists"));
    }

    @Test
    void getAllKeys_Success() throws Exception {
        // Arrange
        List<Key> keys = List.of(new Key(), new Key());

        when(keyRepository.findAll()).thenReturn(keys);

        // Act & Assert
        mockMvc.perform(get("/keys/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(keys.size()));
    }

    @Test
    void fetchKeyRequests_Success() throws Exception {
        // Arrange
        String email = "test@example.com";
        List<KeyBorrow> keyBorrows = List.of(new KeyBorrow(), new KeyBorrow());

        when(keyBorrowRepository.findByBorrowerEmail(email)).thenReturn(keyBorrows);

        // Act & Assert
        mockMvc.perform(get("/keys/requests/{email}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(keyBorrows.size()));
    }

    @Test
    void deleteKey_Success() throws Exception {
        // Arrange
        String keyId = "key123";
        String location = "location1";
        Key key = new Key();
        key.setKeyId(keyId);
        key.setLocation(location);

        // Act & Assert
        mockMvc.perform(post("/keys/delete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"key123\", \"location\":\"location1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Key deleted successfully"));

        verify(keyService, times(1)).deleteKey(keyId, location);
    }

    @Test
    void getKeys_Success() throws Exception {
        // Arrange
        String email = "test@example.com";
        List<Key> keys = List.of(new Key(), new Key());

        when(keyRepository.findByBorrowedBy(email)).thenReturn(keys);

        // Act & Assert
        mockMvc.perform(get("/keys/get-keys/{email}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(keys.size()));
    }
}