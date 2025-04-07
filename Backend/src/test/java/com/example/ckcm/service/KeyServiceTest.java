// src/test/java/com/example/ckcm/services/KeyServiceTest.java
package com.example.ckcm.service;

import com.example.ckcm.entities.Key;
import com.example.ckcm.repositories.KeyRepository;
import com.example.ckcm.services.KeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class KeyServiceTest {

    @Mock
    private KeyRepository keyRepository;

    @InjectMocks
    private KeyService keyService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerKey_Success() {
        // Arrange
        String keyId = "key123";
        String location = "location1";
        Key key = Key.builder()
                .keyId(keyId)
                .location(location)
                .status("Available")
                .borrowedAt(null)
                .borrowedBy(null)
                .owner("Admin")
                .build();

        when(keyRepository.findByKeyIdAndLocation(keyId, location)).thenReturn(Optional.empty());
        when(keyRepository.save(any(Key.class))).thenReturn(key);
        Key result = keyService.registerKey(keyId, location);
        assertNotNull(result);
        assertEquals(keyId, result.getKeyId());
        assertEquals(location, result.getLocation());
        verify(keyRepository, times(1)).findByKeyIdAndLocation(keyId, location);
        verify(keyRepository, times(1)).save(key);
    }

    @Test
    void registerKey_KeyAlreadyExists() {
        String keyId = "123";
        String location = "location1";
        Key key = Key.builder()
                .keyId(keyId)
                .location(location)
                .status("Available")
                .borrowedAt(null)
                .borrowedBy(null)
                .owner("Admin")
                .build();

        when(keyRepository.findByKeyIdAndLocation(keyId, location)).thenReturn(Optional.of(key));

        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            keyService.registerKey(keyId, location);
        });

        assertEquals("Key already exists", exception.getMessage());
        verify(keyRepository, times(1)).findByKeyIdAndLocation(keyId, location);
        verify(keyRepository, never()).save(any(Key.class));
    }

    @Test
    void deleteKey_Success() {
        // Arrange
        String keyId = "123";
        String location = "location1";

        keyService.deleteKey(keyId, location);

        verify(keyRepository, times(1)).deleteByKeyIdAndLocation(keyId, location);
    }
}