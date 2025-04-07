// src/test/java/com/example/ckcm/controller/CrControllerTest.java
package com.example.ckcm.controller;

import com.example.ckcm.entities.Key;
import com.example.ckcm.entities.KeyBorrow;
import com.example.ckcm.repositories.KeyBorrowRepository;
import com.example.ckcm.repositories.KeyRepository;
import com.example.ckcm.services.KeyBorrowService;
import com.example.ckcm.services.KeyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CrControllerTest {

    @Mock
    private KeyRepository keyRepository;

    @Mock
    private KeyService keyService;

    @Mock
    private KeyBorrowService keyBorrowService;

    @Mock
    private KeyBorrowRepository keyBorrowRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @InjectMocks
    private CrController crController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(crController).build();
    }

    @Test
    void requestKeyFromCr_Success() throws Exception {
        // Arrange
        KeyBorrow request = new KeyBorrow();
        request.setKeyId("key123");
        request.setBorrowerEmail("test@example.com");
        request.setStartTime(LocalTime.of(9, 0));
        request.setEndTime(LocalTime.of(10, 0));
        request.setLocation("location1");

        Key key = new Key();
        key.setKeyId("key123");
        key.setLocation("location1");
        key.setStatus("Available");

        when(keyBorrowService.isKeyAvailable("key123", request.getStartTime(), request.getEndTime())).thenReturn(true);
        when(keyRepository.findByBorrowedBy("test@example.com")).thenReturn(List.of());
        when(keyRepository.findByKeyIdAndLocation("key123", "location1")).thenReturn(Optional.of(key));
        when(keyBorrowRepository.save(any(KeyBorrow.class))).thenReturn(request);

        // Act & Assert
        mockMvc.perform(post("/cr/request-key-borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"key123\", \"borrowerEmail\":\"test@example.com\", \"startTime\":\"09:00:00\", \"endTime\":\"10:00:00\", \"location\":\"location1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Key Borrow Requested Submitted Successfully!! Waiting For CR`s Approval"));

        verify(keyBorrowRepository, times(1)).save(any(KeyBorrow.class));
    }

    @Test
    void approveKeyRequest_Success() throws Exception {
        // Arrange
        Long id = 1L;
        KeyBorrow borrowRequest = new KeyBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Pending");
        borrowRequest.setKeyId("key123");
        borrowRequest.setLocation("location1");
        borrowRequest.setBorrowerEmail("test@example.com");

        Key key = new Key();
        key.setKeyId("key123");
        key.setLocation("location1");
        key.setStatus("Available");

        when(keyBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));
        when(keyRepository.findByKeyIdAndLocation("key123", "location1")).thenReturn(Optional.of(key));

        // Act & Assert
        mockMvc.perform(post("/cr/approve-key/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow Request Has been Approved Successfully"));

        verify(keyBorrowRepository, times(1)).save(borrowRequest);
        verify(keyRepository, times(1)).save(key);
    }

    @Test
    void denyKeyRequest_Success() throws Exception {
        // Arrange
        Long id = 1L;
        KeyBorrow borrowRequest = new KeyBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Pending");
        borrowRequest.setKeyId("key123");
        borrowRequest.setLocation("location1");
        borrowRequest.setBorrowerEmail("test@example.com");

        Key key = new Key();
        key.setKeyId("key123");
        key.setLocation("location1");
        key.setStatus("Pending");

        when(keyBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));
        when(keyRepository.findByKeyIdAndLocation("key123", "location1")).thenReturn(Optional.of(key));

        // Act & Assert
        mockMvc.perform(post("/cr/deny-key/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow request denied."));

        verify(keyBorrowRepository, times(1)).save(borrowRequest);
    }

    @Test
    void fetchCrBorrowRequests_Success() throws Exception {
        // Arrange
        String email = "test@example.com";
        List<KeyBorrow> keyBorrows = List.of(new KeyBorrow(), new KeyBorrow());

        when(keyBorrowRepository.findByBorrowFrom(email)).thenReturn(keyBorrows);

        // Act & Assert
        mockMvc.perform(get("/cr/crBorrow/{email}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(keyBorrows.size()));
    }

    @Test
    void requestReturnKey_Success() throws Exception {
        // Arrange
        KeyBorrow returnRequest = new KeyBorrow();
        returnRequest.setKeyId("key123");
        returnRequest.setBorrowerEmail("test@example.com");

        KeyBorrow borrowRequest = new KeyBorrow();
        borrowRequest.setKeyId("key123");
        borrowRequest.setBorrowerEmail("test@example.com");
        borrowRequest.setStatus("Approved");

        KeyBorrow borrowRequest1 = new KeyBorrow();
        borrowRequest1.setKeyId("key123");
        borrowRequest1.setBorrowerEmail("test@example.com");
        borrowRequest1.setStatus("Approved");

        when(keyBorrowRepository.findByKeyIdAndBorrowerEmailAndStatus("key123", "test@example.com", "Approved"))
                .thenReturn(Optional.of(borrowRequest));
        when(keyBorrowRepository.findByKeyIdAndBorrowFromAndStatus("key123", "test@example.com", "Approved"))
                .thenReturn(Optional.of(borrowRequest1));

        // Act & Assert
        mockMvc.perform(post("/cr/request-key-return")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"key123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Return Request Submitted Successfully!! Waiting For CR`s Approval"));

        verify(keyBorrowRepository, times(1)).save(borrowRequest);
    }

    @Test
    void approveKeyReturn_Success() throws Exception {
        // Arrange
        Long id = 1L;
        KeyBorrow borrowRequest = new KeyBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Return Requested");
        borrowRequest.setKeyId("key123");
        borrowRequest.setBorrowerEmail("test@example.com");

        Key key = new Key();
        key.setKeyId("key123");
        key.setStatus("Borrowed");

        KeyBorrow borrow1 = new KeyBorrow();
        borrow1.setKeyId("key123");
        borrow1.setBorrowerEmail("test@example.com");
        borrow1.setStatus("Approved");

        when(keyBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));
        when(keyBorrowRepository.findByKeyIdAndBorrowFromAndStatus("key123", "test@example.com", "Approved"))
                .thenReturn(Optional.of(borrow1));
        when(keyRepository.findByKeyId("key123")).thenReturn(Optional.of(key));

        // Act & Assert
        mockMvc.perform(post("/cr/approve-key-return/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"key123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Key return approved."));

        verify(keyBorrowRepository, times(1)).save(borrowRequest);
        verify(keyRepository, times(1)).save(key);
    }

    @Test
    void denyKeyReturn_Success() throws Exception {
        // Arrange
        Long id = 1L;
        KeyBorrow borrowRequest = new KeyBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Return Requested");
        borrowRequest.setKeyId("key123");
        borrowRequest.setBorrowerEmail("test@example.com");

        KeyBorrow borrow1 = new KeyBorrow();
        borrow1.setKeyId("key123");
        borrow1.setBorrowerEmail("test@example.com");
        borrow1.setStatus("Approved");

        when(keyBorrowRepository.findByIdAndStatus(id, "Return Requested")).thenReturn(Optional.of(borrowRequest));
        when(keyBorrowRepository.findByKeyIdAndBorrowFromAndStatus("key123", "test@example.com", "Approved"))
                .thenReturn(Optional.of(borrow1));

        // Act & Assert
        mockMvc.perform(post("/cr/deny-key-return/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"key123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Key return request denied."));

        verify(keyBorrowRepository, times(1)).save(borrowRequest);
    }
}