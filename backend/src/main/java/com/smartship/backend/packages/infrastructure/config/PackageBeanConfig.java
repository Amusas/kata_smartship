package com.smartship.backend.packages.infrastructure.config;

import com.smartship.backend.packages.application.service.PackageService;
import com.smartship.backend.packages.domain.repository.PackageRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PackageBeanConfig {

    @Bean
    public PackageService packageService(PackageRepository packageRepository) {
        return new PackageService(packageRepository);
    }
}
