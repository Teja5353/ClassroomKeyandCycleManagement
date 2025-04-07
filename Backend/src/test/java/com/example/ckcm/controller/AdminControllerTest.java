// src/test/java/com/example/ckcm/controller/AdminControllerTest.java
package com.example.ckcm.controller;

import com.example.ckcm.auth.AuthenticationResponse;
import com.example.ckcm.entities.*;
import com.example.ckcm.repositories.CycleBorrowRepository;
import com.example.ckcm.repositories.CycleRepository;
import com.example.ckcm.repositories.KeyBorrowRepository;
import com.example.ckcm.repositories.KeyRepository;
import com.example.ckcm.services.AuthenticationService;
import com.example.ckcm.services.KeyBorrowService;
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

class AdminControllerTest {

    @Mock
    private CycleBorrowRepository cycleBorrowRepository;

    @Mock
    private CycleRepository cycleRepository;

    @Mock
    private SimpMessagingTemplate messagingTemplate;

    @Mock
    private KeyRepository keyRepository;

    @Mock
    private KeyBorrowRepository keyBorrowRepository;

    @Mock
    private KeyBorrowService keyBorrowService;

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private AdminController adminController;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(adminController).build();
    }

    @Test
    void getBorrowRequests_Success() throws Exception {
        // Arrange
        List<CycleBorrow> borrowRequests = List.of(new CycleBorrow(), new CycleBorrow());

        when(cycleBorrowRepository.findAll()).thenReturn(borrowRequests);

        // Act & Assert
        mockMvc.perform(get("/admin/borrow-requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(borrowRequests.size()));
    }

    @Test
    void approveBorrow_Success() throws Exception {
        // Arrange
        Long id = 1L;
        CycleBorrow borrowRequest = new CycleBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Pending");
        borrowRequest.setCycleId("cycle123");
        borrowRequest.setBorrowerEmail("test@example.com");

        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");
        cycle.setStatus("Available");

        when(cycleBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));
        when(cycleRepository.findByCycleId("cycle123")).thenReturn(Optional.of(cycle));

        // Act & Assert
        mockMvc.perform(post("/admin/approve/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow request approved."));

        verify(cycleBorrowRepository, times(1)).save(borrowRequest);
        verify(cycleRepository, times(1)).save(cycle);
    }

    @Test
    void denyBorrow_Success() throws Exception {
        // Arrange
        Long id = 1L;
        CycleBorrow borrowRequest = new CycleBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Pending");
        borrowRequest.setCycleId("cycle123");
        borrowRequest.setBorrowerEmail("test@example.com");

        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");
        cycle.setStatus("Pending");

        when(cycleBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));
        when(cycleRepository.findByCycleId("cycle123")).thenReturn(Optional.of(cycle));

        // Act & Assert
        mockMvc.perform(post("/admin/deny/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow request denied."));

        verify(cycleBorrowRepository, times(1)).save(borrowRequest);
        verify(cycleRepository, times(1)).save(cycle);
    }

    @Test
    void createBorrowRequest_Success() throws Exception {
        // Arrange
        CycleBorrow borrowRequest = new CycleBorrow();
        borrowRequest.setCycleId("cycle123");
        borrowRequest.setBorrowerEmail("test@example.com");

        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");
        cycle.setStatus("Available");

        when(cycleRepository.findByCycleId("cycle123")).thenReturn(Optional.of(cycle));
        when(cycleBorrowRepository.save(any(CycleBorrow.class))).thenReturn(borrowRequest);

        // Act & Assert
        mockMvc.perform(post("/admin/request-borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cycleId\":\"cycle123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow request submitted successfully."));

        verify(cycleBorrowRepository, times(1)).save(any(CycleBorrow.class));
    }

    @Test
    void requestCycleReturn_Success() throws Exception {
        // Arrange
        CycleBorrow returnRequest = new CycleBorrow();
        returnRequest.setCycleId("cycle123");
        returnRequest.setBorrowerEmail("test@example.com");

        CycleBorrow borrowRequest = new CycleBorrow();
        borrowRequest.setCycleId("cycle123");
        borrowRequest.setBorrowerEmail("test@example.com");
        borrowRequest.setStatus("Approved");

        when(cycleBorrowRepository.findByCycleIdAndBorrowerEmailAndStatus("cycle123", "test@example.com", "Approved"))
                .thenReturn(Optional.of(borrowRequest));

        // Act & Assert
        mockMvc.perform(post("/admin/request-return")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"cycleId\":\"cycle123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Return request submitted successfully."));

        verify(cycleBorrowRepository, times(1)).save(borrowRequest);
    }

    @Test
    void approveCycleReturn_Success() throws Exception {
        // Arrange
        Long id = 1L;
        CycleBorrow borrowRequest = new CycleBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Return Requested");
        borrowRequest.setCycleId("cycle123");
        borrowRequest.setBorrowerEmail("test@example.com");

        Cycle cycle = new Cycle();
        cycle.setCycleId("cycle123");
        cycle.setStatus("Borrowed");

        when(cycleBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));
        when(cycleRepository.findByCycleId("cycle123")).thenReturn(Optional.of(cycle));

        // Act & Assert
        mockMvc.perform(post("/admin/approve-return/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Cycle return approved."));

        verify(cycleBorrowRepository, times(1)).save(borrowRequest);
        verify(cycleRepository, times(1)).save(cycle);
    }

    @Test
    void denyCycleReturn_Success() throws Exception {
        // Arrange
        Long id = 1L;
        CycleBorrow borrowRequest = new CycleBorrow();
        borrowRequest.setId(id);
        borrowRequest.setStatus("Return Requested");
        borrowRequest.setCycleId("cycle123");
        borrowRequest.setBorrowerEmail("test@example.com");

        when(cycleBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));

        // Act & Assert
        mockMvc.perform(post("/admin/deny-return/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Cycle return request denied."));

        verify(cycleBorrowRepository, times(1)).save(borrowRequest);
    }

    @Test
    void createKeyBorrowRequest_Success() throws Exception {
        // Arrange
        KeyBorrow request = new KeyBorrow();
        request.setKeyId("key123");
        request.setBorrowerEmail("test@example.com");
        request.setStartTime(LocalTime.of(9, 0));
        request.setEndTime(LocalTime.of(10, 0));

        Key key = new Key();
        key.setKeyId("key123");
        key.setLocation("location1");
        key.setStatus("Available");

        when(keyBorrowService.isKeyAvailable("key123", request.getStartTime(), request.getEndTime())).thenReturn(true);
        when(keyRepository.findByKeyIdAndLocation("key123", "location1")).thenReturn(Optional.of(key));
        when(keyBorrowRepository.save(any(KeyBorrow.class))).thenReturn(request);

        // Act & Assert
        mockMvc.perform(post("/admin/request-key-borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"key123\", \"borrowerEmail\":\"test@example.com\", \"startTime\":\"09:00:00\", \"endTime\":\"10:00:00\", \"location\":\"location1\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow Request Submitted Successfully"));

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
        mockMvc.perform(post("/admin/approve-key/{id}", id))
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
        mockMvc.perform(post("/admin/deny-key/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Borrow request denied."));

        verify(keyBorrowRepository, times(1)).save(borrowRequest);
        verify(keyRepository, times(1)).save(key);
    }

    @Test
    void changePassword_Success() throws Exception {
        // Arrange
        String email = "test@example.com";
        String oldPassword = "oldPassword";
        String newPassword = "newPassword";

        when(authenticationService.authenticate(any())).thenReturn(new AuthenticationResponse("token123", Role.USER,"test@example.com"));
        doNothing().when(authenticationService).changePassword(email, newPassword);

        // Act & Assert
        mockMvc.perform(post("/admin/changePassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"test@example.com\", \"password\":\"oldPassword\", \"newPassword\":\"newPassword\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Password Changed Successfully"));

        verify(authenticationService, times(1)).changePassword(email, newPassword);
    }

    @Test
    void requestKeyReturn_Success() throws Exception {
        // Arrange
        KeyBorrow returnRequest = new KeyBorrow();
        returnRequest.setKeyId("key123");
        returnRequest.setBorrowerEmail("test@example.com");

        KeyBorrow borrowRequest = new KeyBorrow();
        borrowRequest.setKeyId("key123");
        borrowRequest.setBorrowerEmail("test@example.com");
        borrowRequest.setStatus("Approved");

        when(keyBorrowRepository.findByKeyIdAndBorrowerEmailAndStatus("key123", "test@example.com", "Approved"))
                .thenReturn(Optional.of(borrowRequest));

        // Act & Assert
        mockMvc.perform(post("/admin/request-key-return")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"keyId\":\"key123\", \"borrowerEmail\":\"test@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Return request submitted successfully."));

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

        when(keyBorrowRepository.findById(id)).thenReturn(Optional.of(borrowRequest));
        when(keyRepository.findByKeyId("key123")).thenReturn(Optional.of(key));

        // Act & Assert
        mockMvc.perform(post("/admin/approve-key-return/{id}", id))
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

        when(keyBorrowRepository.findByIdAndStatus(id, "Return Requested")).thenReturn(Optional.of(borrowRequest));

        // Act & Assert
        mockMvc.perform(post("/admin/deny-key-return/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Key return request denied."));

        verify(keyBorrowRepository, times(1)).save(borrowRequest);
    }

    @Test
    void getBorrowedKeysByEmail_Success() throws Exception {
        // Arrange
        String email = "test@example.com";
        List<KeyBorrow> keyBorrows = List.of(new KeyBorrow(), new KeyBorrow());

        when(keyBorrowRepository.findByBorrowerEmailAndStatus(email, "Approved")).thenReturn(keyBorrows);

        // Act & Assert
        mockMvc.perform(get("/admin/borrowed-keys/{email}", email))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(keyBorrows.size()));
    }
}