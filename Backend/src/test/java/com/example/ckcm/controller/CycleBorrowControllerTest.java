// src/test/java/com/example/ckcm/controller/CycleBorrowControllerTest.java
package com.example.ckcm.controller;

import com.example.ckcm.entities.Cycle;
import com.example.ckcm.entities.CycleBorrow;
import com.example.ckcm.repositories.CycleBorrowRepository;
import com.example.ckcm.repositories.CycleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CycleBorrowControllerTest {

    @Mock
    private CycleBorrowRepository cycleBorrowRepository;

    @Mock
    private CycleRepository cycleRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private CycleBorrowController cycleBorrowController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(cycleBorrowController).build();
    }

    @Test
    void requestBorrow_Success() throws Exception {
        // Arrange
        CycleBorrow request = new CycleBorrow();
        request.setCycleId("cycle123");
        request.setBorrowerEmail("test@example.com");

        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");
        cycle.setStatus("Available");

        when(cycleRepository.findByCycleId("cycle123")).thenReturn(Optional.of(cycle));
        when(cycleBorrowRepository.save(any(CycleBorrow.class))).thenReturn(request);

        // Act & Assert
        mockMvc.perform(post("/cycles/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cycleId\":\"cycle123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow request sent to admin."))
                .andExpect(jsonPath("$.borrowRequestId").value(request.getId()));

        verify(cycleBorrowRepository, times(1)).save(any(CycleBorrow.class));
        verify(cycleRepository, times(1)).save(cycle);
        verify(messagingTemplate, times(1)).convertAndSend(eq("/topic/admin/notifications"), any(Object.class));
    }

    @Test
    void requestBorrow_CycleNotAvailable() throws Exception {
        // Arrange
        CycleBorrow request = new CycleBorrow();
        request.setCycleId("cycle123");
        request.setBorrowerEmail("test@example.com");

        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");
        cycle.setStatus("Borrowed");

        when(cycleRepository.findByCycleId("cycle123")).thenReturn(Optional.of(cycle));

        // Act & Assert
        mockMvc.perform(post("/cycles/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cycleId\":\"cycle123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Cycle is not available."));

        verify(cycleBorrowRepository, times(0)).save(any(CycleBorrow.class));
        verify(cycleRepository, times(0)).save(cycle);
    }

    @Test
    void getBorrowRequests_Success() throws Exception {
        // Arrange
        String email = "test@example.com";
        List<CycleBorrow> borrowRequests = List.of(new CycleBorrow(), new CycleBorrow());

        when(cycleBorrowRepository.findByBorrowerEmail(email)).thenReturn(borrowRequests);

        // Act & Assert
        mockMvc.perform(get("/cycles/requests/{email}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(borrowRequests.size()));

        verify(cycleBorrowRepository, times(2)).findByBorrowerEmail(email);
    }
}