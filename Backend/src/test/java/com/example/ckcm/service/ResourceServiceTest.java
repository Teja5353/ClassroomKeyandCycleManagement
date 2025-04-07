// src/test/java/com/example/ckcm/services/ResourceServiceTest.java
package com.example.ckcm.services;

import com.example.ckcm.entities.Cycle;
import com.example.ckcm.entities.Key;
import com.example.ckcm.entities.Role;
import com.example.ckcm.entities.User;
import com.example.ckcm.repositories.CycleRepository;
import com.example.ckcm.repositories.KeyRepository;
import com.example.ckcm.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ResourceServiceTest {

    @Mock
    private CycleRepository cycleRepository;

    @Mock
    private KeyRepository keyRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ResourceService resourceService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getAvailableResources_UserRole() {
        // Arrange
        String email = "user@example.com";
        User user = new User();
        user.setEmail(email);
        user.setRole(Role.USER);

        List<Cycle> availableCycles = List.of(new Cycle(), new Cycle());

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(cycleRepository.findByStatus("Available")).thenReturn(availableCycles);

        // Act
        List<?> result = resourceService.getAvailableResources(email);

        // Assert
        assertEquals(availableCycles, result);
        verify(userRepository, times(1)).findByEmail(email);
        verify(cycleRepository, times(1)).findByStatus("Available");
    }

    @Test
    void getAvailableResources_AdminRole() {
        // Arrange
        String email = "admin@example.com";
        User user = new User();
        user.setEmail(email);
        user.setRole(Role.ADMIN);

        List<Key> availableKeys = List.of(new Key(), new Key());
        List<Cycle> availableCycles = List.of(new Cycle(), new Cycle());

        when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
        when(keyRepository.findByStatus("Available")).thenReturn(availableKeys);
        when(cycleRepository.findByStatus("Available")).thenReturn(availableCycles);

        // Act
        List<?> result = resourceService.getAvailableResources(email);

        // Assert
        assertEquals(List.of(availableKeys, availableCycles), result);
        verify(userRepository, times(1)).findByEmail(email);
        verify(keyRepository, times(1)).findByStatus("Available");
        verify(cycleRepository, times(1)).findByStatus("Available");
    }

    @Test
    void getAvailableResources_UserNotFound() {
        // Arrange
        String email = "unknown@example.com";

        when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act
        List<?> result = resourceService.getAvailableResources(email);

        // Assert
        assertEquals(List.of(), result);
        verify(userRepository, times(1)).findByEmail(email);
        verifyNoMoreInteractions(cycleRepository, keyRepository);
    }
}