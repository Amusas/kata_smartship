package com.smartship.backend.packages.application.service;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.exception.PackageNotFoundException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.domain.repository.PackageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PackageServiceTest {

    @Mock
    private PackageRepository packageRepository;

    @InjectMocks
    private PackageService packageService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPackage_Success() {
        when(packageRepository.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

        PackageResponseDto res = packageService.createPackage(15.0, "10x10", "Alice");

        assertNotNull(res.trackingId());
        assertTrue(res.trackingId().startsWith("TRK-"));
        assertEquals(15.0, res.weight());
        assertEquals("10x10", res.dimensions());
        assertEquals("Alice", res.recipient());
        assertEquals(PackageStatus.RECIBIDO, res.status());
    }

    @Test
    void listAllPackages() {
        Package pkg = new Package("TRK-001", 5.0, "1x1", "Bob", PackageStatus.EN_TRANSITO);
        when(packageRepository.findAll()).thenReturn(Collections.singletonList(pkg));

        List<PackageResponseDto> res = packageService.listAll();
        
        assertEquals(1, res.size());
        assertEquals("TRK-001", res.get(0).trackingId());
    }

    @Test
    void changeState_Success() {
        Package pkg = new Package("TRK-001", 5.0, "1x1", "Bob", PackageStatus.RECIBIDO);
        when(packageRepository.findByTrackingId("TRK-001")).thenReturn(Optional.of(pkg));
        when(packageRepository.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

        PackageResponseDto res = packageService.changeState("TRK-001", PackageStatus.EN_TRANSITO);
        
        assertEquals(PackageStatus.EN_TRANSITO, res.status());
    }

    @Test
    void changeState_PackageNotFound() {
        when(packageRepository.findByTrackingId("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(PackageNotFoundException.class, () -> 
            packageService.changeState("UNKNOWN", PackageStatus.EN_TRANSITO)
        );
    }

    @Test
    void changeState_RejectsRecibidoToEntregadoDirectly() {
        Package pkg = new Package("TRK-001", 5.0, "1x1", "Bob", PackageStatus.RECIBIDO);
        when(packageRepository.findByTrackingId("TRK-001")).thenReturn(Optional.of(pkg));

        assertThrows(InvalidPackageStateException.class, () ->
            packageService.changeState("TRK-001", PackageStatus.ENTREGADO)
        );
        verify(packageRepository, never()).save(any(Package.class));
    }
}
