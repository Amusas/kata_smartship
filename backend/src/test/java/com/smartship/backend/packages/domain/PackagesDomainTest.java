package com.smartship.backend.packages.domain;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PackagesDomainTest {

    @Test
    void testPackageCreation() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.RECIBIDO);
        
        assertEquals("TRK-123", pkg.getTrackingId());
        assertEquals(10.5, pkg.getWeight());
        assertEquals("1x1x1", pkg.getDimensions());
        assertEquals("John", pkg.getRecipient());
        assertEquals(PackageStatus.RECIBIDO, pkg.getStatus());
    }

    @Test
    void testValidTransitions() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.RECIBIDO);
        
        pkg.advanceState(PackageStatus.EN_TRANSITO);
        assertEquals(PackageStatus.EN_TRANSITO, pkg.getStatus());
        
        pkg.advanceState(PackageStatus.ENTREGADO);
        assertEquals(PackageStatus.ENTREGADO, pkg.getStatus());
    }

    @Test
    void testRecibidoToEntregadoDirectly_ThrowsException() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.RECIBIDO);
        
        InvalidPackageStateException ex = assertThrows(InvalidPackageStateException.class, () -> 
            pkg.advanceState(PackageStatus.ENTREGADO)
        );
        
        assertTrue(ex.getMessage().contains("RECIBIDO no puede pasar a ENTREGADO directamente"));
    }

    @Test
    void testEnTransitoToRecibido_ThrowsException() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.EN_TRANSITO);
        
        assertThrows(InvalidPackageStateException.class, () -> 
            pkg.advanceState(PackageStatus.RECIBIDO)
        );
    }

    @Test
    void testEntregadoToAnything_ThrowsException() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.ENTREGADO);
        
        assertThrows(InvalidPackageStateException.class, () -> 
            pkg.advanceState(PackageStatus.EN_TRANSITO)
        );
    }
}
