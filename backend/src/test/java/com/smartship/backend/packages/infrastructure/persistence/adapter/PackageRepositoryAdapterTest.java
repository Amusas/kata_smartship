package com.smartship.backend.packages.infrastructure.persistence.adapter;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import com.smartship.backend.packages.infrastructure.persistence.repository.JpaPackageRepository;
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

class PackageRepositoryAdapterTest {

    @Mock
    private JpaPackageRepository jpaPackageRepository;

    @InjectMocks
    private PackageRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save() {
        Package pkg = new Package("T1", 10.0, "D", "R", PackageStatus.RECIBIDO);
        when(jpaPackageRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Package saved = adapter.save(pkg);
        assertEquals("T1", saved.getTrackingId());
    }

    @Test
    void findByTrackingId() {
        PackageEntity e = new PackageEntity();
        e.setTrackingId("T1");
        e.setWeight(1.0);
        e.setDimensions("D");
        e.setRecipient("R");
        e.setStatus(PackageStatus.RECIBIDO);
        
        when(jpaPackageRepository.findById("T1")).thenReturn(Optional.of(e));

        Optional<Package> pkg = adapter.findByTrackingId("T1");
        assertTrue(pkg.isPresent());
        assertEquals("T1", pkg.get().getTrackingId());
    }

    @Test
    void findAll() {
        when(jpaPackageRepository.findAll()).thenReturn(Collections.emptyList());
        List<Package> list = adapter.findAll();
        assertTrue(list.isEmpty());
    }
}
