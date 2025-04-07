// src/test/java/com/example/ckcm/controller/CycleControllerTest.java
package com.example.ckcm.controller;

import com.example.ckcm.entities.Cycle;
import com.example.ckcm.repositories.CycleRepository;
import com.example.ckcm.services.CycleService;
import com.example.ckcm.util.QrCodeGenerator;
import com.google.zxing.WriterException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CycleControllerTest {

    @Mock
    private CycleService cycleService;

    @Mock
    private QrCodeGenerator qrCodeGenerator;

    @Mock
    private CycleRepository cycleRepository;

    @InjectMocks
    private CycleController cycleController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(cycleController).build();
    }

    @Test
    void saveCycle_Success() throws Exception {
        // Arrange
        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");
        cycle.setQrCode("cycle123.png");

        when(cycleService.registerCycle(anyString(), anyString(), anyString())).thenReturn(cycle);

        // Act & Assert
        mockMvc.perform(post("/cycles/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cycleId\":\"cycle123\", \"location\":\"location1\", \"gearType\":\"gear1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.qrCodeUrl").value("http://localhost:8082/cycles/download?filename=cycle123.png"));

        verify(cycleService, times(1)).registerCycle(anyString(), anyString(), anyString());
    }

    @Test
    void getAllCycles_Success() throws Exception {
        // Arrange
        List<Cycle> cycles = List.of(new Cycle(), new Cycle());

        when(cycleService.getAll()).thenReturn(cycles);

        // Act & Assert
        mockMvc.perform(get("/cycles/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(cycles.size()));

        verify(cycleService, times(2)).getAll();
    }

    @Test
    void getCycleById_Success() throws Exception {
        // Arrange
        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");

        when(cycleService.getCycleByCycleId("cycle123")).thenReturn(Optional.of(cycle));

        // Act & Assert
        mockMvc.perform(get("/cycles/{id}", "cycle123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cycleId").value("cycle123"));

        verify(cycleService, times(1)).getCycleByCycleId("cycle123");
    }

    @Test
    void getCycleById_NotFound() throws Exception {
        // Arrange
        when(cycleService.getCycleByCycleId("cycle123")).thenReturn(Optional.empty());

        // Act & Assert
        mockMvc.perform(get("/cycles/{id}", "cycle123"))
                .andExpect(status().isNotFound());

        verify(cycleService, times(1)).getCycleByCycleId("cycle123");
    }

    @Test
    void deleteCycle_Success() throws Exception {
        // Act & Assert
        mockMvc.perform(post("/cycles/delete/{cycleId}", "cycle123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Cycle deleted successfully"));

        verify(cycleService, times(1)).deleteCycle("cycle123");
    }

    @Test
    void getCycles_Success() throws Exception {
        // Arrange
        List<Cycle> cycles = List.of(new Cycle(), new Cycle());

        when(cycleRepository.findByBorrowedBy("test@example.com")).thenReturn(cycles);

        // Act & Assert
        mockMvc.perform(get("/cycles/get-cycles/{email}", "test@example.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(cycles.size()));

        verify(cycleRepository, times(1)).findByBorrowedBy("test@example.com");
    }
}