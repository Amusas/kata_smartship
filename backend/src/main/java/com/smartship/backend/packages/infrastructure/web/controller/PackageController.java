package com.smartship.backend.packages.infrastructure.web.controller;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.application.usecase.ChangePackageStateUseCase;
import com.smartship.backend.packages.application.usecase.CreatePackageUseCase;
import com.smartship.backend.packages.application.usecase.ListPackagesUseCase;
import com.smartship.backend.packages.infrastructure.web.dto.request.ChangeStateRequest;
import com.smartship.backend.packages.infrastructure.web.dto.request.CreatePackageRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/packages")
@Slf4j
public class PackageController {

    private final CreatePackageUseCase createPackageUseCase;
    private final ListPackagesUseCase listPackagesUseCase;
    private final ChangePackageStateUseCase changePackageStateUseCase;

    public PackageController(CreatePackageUseCase createPackageUseCase, 
                             ListPackagesUseCase listPackagesUseCase, 
                             ChangePackageStateUseCase changePackageStateUseCase) {
        this.createPackageUseCase = createPackageUseCase;
        this.listPackagesUseCase = listPackagesUseCase;
        this.changePackageStateUseCase = changePackageStateUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ResponseEntity<PackageResponseDto> createPackage(@Valid @RequestBody CreatePackageRequest request) {
        log.info("Request to create new package for recipient: {}", request.recipient());
        PackageResponseDto response = createPackageUseCase.createPackage(
                request.weight(), request.dimensions(), request.recipient());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'REPARTIDOR')")
    public ResponseEntity<List<PackageResponseDto>> listPackages() {
        log.info("Request to list all packages");
        return ResponseEntity.ok(listPackagesUseCase.listAll());
    }

    @PatchMapping("/{trackingId}/state")
    @PreAuthorize("hasRole('REPARTIDOR')")
    public ResponseEntity<PackageResponseDto> changeState(
            @PathVariable String trackingId,
            @Valid @RequestBody ChangeStateRequest request) {
        log.info("Request to change package {} state to {}", trackingId, request.status());
        return ResponseEntity.ok(changePackageStateUseCase.changeState(trackingId, request.status()));
    }
}
