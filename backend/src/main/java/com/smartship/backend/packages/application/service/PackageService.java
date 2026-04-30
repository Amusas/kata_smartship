package com.smartship.backend.packages.application.service;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.application.usecase.ChangePackageStateUseCase;
import com.smartship.backend.packages.application.usecase.CreatePackageUseCase;
import com.smartship.backend.packages.application.usecase.ListPackagesUseCase;
import com.smartship.backend.packages.domain.exception.PackageNotFoundException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.domain.repository.PackageRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class PackageService implements CreatePackageUseCase, ListPackagesUseCase, ChangePackageStateUseCase {

    private final PackageRepository packageRepository;

    public PackageService(PackageRepository packageRepository) {
        this.packageRepository = packageRepository;
    }

    @Override
    public PackageResponseDto createPackage(Double weight, String dimensions, String recipient) {
        String trackingId = "TRK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Package pkg = new Package(trackingId, weight, dimensions, recipient, PackageStatus.RECIBIDO);
        Package saved = packageRepository.save(pkg);
        return toDto(saved);
    }

    @Override
    public List<PackageResponseDto> listAll() {
        return packageRepository.findAll().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @Override
    public PackageResponseDto changeState(String trackingId, PackageStatus newStatus) {
        Package pkg = packageRepository.findByTrackingId(trackingId)
                .orElseThrow(() -> new PackageNotFoundException("Package with tracking ID " + trackingId + " not found."));
        
        // This leverages the State pattern internally
        pkg.advanceState(newStatus);
        
        Package updated = packageRepository.save(pkg);
        return toDto(updated);
    }

    private PackageResponseDto toDto(Package pkg) {
        return new PackageResponseDto(
                pkg.getTrackingId(),
                pkg.getWeight(),
                pkg.getDimensions(),
                pkg.getRecipient(),
                pkg.getStatus()
        );
    }
}
