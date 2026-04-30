package com.smartship.backend.packages.infrastructure.config;

import com.smartship.backend.packages.application.service.PackageService;
import com.smartship.backend.packages.domain.repository.PackageRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class PackageBeanConfigTest {

    @Test
    void createsPackageServiceBean() {
        PackageService service = new PackageBeanConfig().packageService(mock(PackageRepository.class));

        assertNotNull(service);
    }
}
