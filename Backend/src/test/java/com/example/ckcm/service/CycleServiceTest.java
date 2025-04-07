// src/test/java/com/example/ckcm/services/CycleServiceTest.java
package com.example.ckcm.service;

import com.example.ckcm.entities.Cycle;
import com.example.ckcm.repositories.CycleRepository;
import com.example.ckcm.services.CycleService;
import com.example.ckcm.util.QrCodeGenerator;
import com.google.zxing.WriterException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CycleServiceTest {

    @Mock
    private CycleRepository cycleRepository;

    @Mock
    private QrCodeGenerator qrCodeService;

    @InjectMocks
    private CycleService cycleService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void registerCycle_Success() throws IOException, WriterException {
        // Arrange
        String cycleNumber = "C123";
        String location = "Location1";
        String gearOrNonGear = "Gear";
        String qrCode = "QRCodeContent";

        when(cycleRepository.existsByCycleId(cycleNumber)).thenReturn(false);
        when(qrCodeService.generateQrCodeFile(cycleNumber, 300, 300)).thenReturn(qrCode);

        Cycle cycle = Cycle.builder()
                .cycleId(cycleNumber)
                .gearType(gearOrNonGear)
                .status("Available")
                .qrCode(qrCode)
                .location(location)
                .borrowedBy(null)
                .borrowedAt(null)
                .build();

        when(cycleRepository.save(any(Cycle.class))).thenReturn(cycle);

        // Act
        Cycle result = cycleService.registerCycle(cycleNumber, location, gearOrNonGear);

        // Assert
        assertEquals(cycleNumber, result.getCycleId());
        assertEquals(location, result.getLocation());
        assertEquals(gearOrNonGear, result.getGearType());
        assertEquals(qrCode, result.getQrCode());
        verify(cycleRepository, times(1)).existsByCycleId(cycleNumber);
        verify(qrCodeService, times(1)).generateQrCodeFile(cycleNumber, 300, 300);
        verify(cycleRepository, times(1)).save(any(Cycle.class));
    }

    @Test
    void registerCycle_CycleIdExists() {
        // Arrange
        String cycleNumber = "C123";
        String location = "Location1";
        String gearOrNonGear = "Gear";

        when(cycleRepository.existsByCycleId(cycleNumber)).thenReturn(true);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, (Executable) () -> {
            cycleService.registerCycle(cycleNumber, location, gearOrNonGear);
        });
        verify(cycleRepository, times(1)).existsByCycleId(cycleNumber);
        verifyNoMoreInteractions(qrCodeService, cycleRepository);
    }

    @Test
    void getAll_Success() {
        // Arrange
        List<Cycle> cycles = List.of(new Cycle(), new Cycle());

        when(cycleRepository.findAll()).thenReturn(cycles);

        // Act
        List<Cycle> result = cycleService.getAll();

        // Assert
        assertEquals(cycles, result);
        verify(cycleRepository, times(1)).findAll();
    }

    @Test
    void getCycleByCycleId_Success() {
        // Arrange
        String cycleId = "C123";
        Cycle cycle = new Cycle();
        cycle.setCycleId(cycleId);

        when(cycleRepository.findByCycleId(cycleId)).thenReturn(Optional.of(cycle));

        // Act
        Optional<Cycle> result = cycleService.getCycleByCycleId(cycleId);

        // Assert
        assertTrue(result.isPresent());
        assertEquals(cycleId, result.get().getCycleId());
        verify(cycleRepository, times(1)).findByCycleId(cycleId);
    }

    @Test
    void deleteCycle_Success() {
        // Arrange
        String cycleId = "C123";

        // Act
        cycleService.deleteCycle(cycleId);

        // Assert
        verify(cycleRepository, times(1)).deleteByCycleId(cycleId);
    }
}