import os

base_dir = "backend/src/main/java/com/smartship/backend"

files = {
    # DOMAIN
    f"{base_dir}/packages/domain/model/PackageStatus.java": """package com.smartship.backend.packages.domain.model;

public enum PackageStatus {
    RECIBIDO,
    EN_TRANSITO,
    ENTREGADO
}
""",

    f"{base_dir}/packages/domain/exception/InvalidPackageStateException.java": """package com.smartship.backend.packages.domain.exception;

public class InvalidPackageStateException extends RuntimeException {
    public InvalidPackageStateException(String message) {
        super(message);
    }
}
""",

    f"{base_dir}/packages/domain/exception/PackageNotFoundException.java": """package com.smartship.backend.packages.domain.exception;

public class PackageNotFoundException extends RuntimeException {
    public PackageNotFoundException(String message) {
        super(message);
    }
}
""",

    f"{base_dir}/packages/domain/state/PackageState.java": """package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public interface PackageState {
    void advanceTo(Package pkg, PackageStatus newStatus);
    PackageStatus getStatus();
}
""",

    f"{base_dir}/packages/domain/state/RecibidoState.java": """package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public class RecibidoState implements PackageState {
    @Override
    public void advanceTo(Package pkg, PackageStatus newStatus) {
        if (newStatus == PackageStatus.EN_TRANSITO) {
            pkg.setState(new EnTransitoState());
        } else {
            throw new InvalidPackageStateException("Un paquete RECIBIDO no puede pasar a " + newStatus.name() + " directamente.");
        }
    }

    @Override
    public PackageStatus getStatus() {
        return PackageStatus.RECIBIDO;
    }
}
""",

    f"{base_dir}/packages/domain/state/EnTransitoState.java": """package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public class EnTransitoState implements PackageState {
    @Override
    public void advanceTo(Package pkg, PackageStatus newStatus) {
        if (newStatus == PackageStatus.ENTREGADO) {
            pkg.setState(new EntregadoState());
        } else {
            throw new InvalidPackageStateException("Un paquete EN_TRANSITO solo puede pasar a ENTREGADO.");
        }
    }

    @Override
    public PackageStatus getStatus() {
        return PackageStatus.EN_TRANSITO;
    }
}
""",

    f"{base_dir}/packages/domain/state/EntregadoState.java": """package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;

public class EntregadoState implements PackageState {
    @Override
    public void advanceTo(Package pkg, PackageStatus newStatus) {
        throw new InvalidPackageStateException("El paquete ya está ENTREGADO y no puede cambiar a " + newStatus.name() + ".");
    }

    @Override
    public PackageStatus getStatus() {
        return PackageStatus.ENTREGADO;
    }
}
""",

    f"{base_dir}/packages/domain/state/PackageStateFactory.java": """package com.smartship.backend.packages.domain.state;

import com.smartship.backend.packages.domain.model.PackageStatus;

public class PackageStateFactory {
    public static PackageState fromStatus(PackageStatus status) {
        return switch (status) {
            case RECIBIDO -> new RecibidoState();
            case EN_TRANSITO -> new EnTransitoState();
            case ENTREGADO -> new EntregadoState();
        };
    }
}
""",

    f"{base_dir}/packages/domain/model/Package.java": """package com.smartship.backend.packages.domain.model;

import com.smartship.backend.packages.domain.state.PackageState;
import com.smartship.backend.packages.domain.state.PackageStateFactory;

public class Package {
    private String trackingId;
    private Double weight;
    private String dimensions;
    private String recipient;
    private PackageState state;

    public Package() {}

    public Package(String trackingId, Double weight, String dimensions, String recipient, PackageStatus status) {
        this.trackingId = trackingId;
        this.weight = weight;
        this.dimensions = dimensions;
        this.recipient = recipient;
        this.state = PackageStateFactory.fromStatus(status);
    }

    public void advanceState(PackageStatus newStatus) {
        this.state.advanceTo(this, newStatus);
    }

    // Getters and setters
    public String getTrackingId() { return trackingId; }
    public void setTrackingId(String trackingId) { this.trackingId = trackingId; }
    
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    
    public String getDimensions() { return dimensions; }
    public void setDimensions(String dimensions) { this.dimensions = dimensions; }
    
    public String getRecipient() { return recipient; }
    public void setRecipient(String recipient) { this.recipient = recipient; }
    
    public PackageStatus getStatus() { return state.getStatus(); }
    public void setState(PackageState state) { this.state = state; }
}
""",

    f"{base_dir}/packages/domain/repository/PackageRepository.java": """package com.smartship.backend.packages.domain.repository;

import com.smartship.backend.packages.domain.model.Package;
import java.util.List;
import java.util.Optional;

public interface PackageRepository {
    Package save(Package pkg);
    Optional<Package> findByTrackingId(String trackingId);
    List<Package> findAll();
}
""",

    # APPLICATION
    f"{base_dir}/packages/application/dto/PackageResponseDto.java": """package com.smartship.backend.packages.application.dto;

import com.smartship.backend.packages.domain.model.PackageStatus;

public record PackageResponseDto(
    String trackingId,
    Double weight,
    String dimensions,
    String recipient,
    PackageStatus status
) {}
""",

    f"{base_dir}/packages/application/usecase/CreatePackageUseCase.java": """package com.smartship.backend.packages.application.usecase;

import com.smartship.backend.packages.application.dto.PackageResponseDto;

public interface CreatePackageUseCase {
    PackageResponseDto createPackage(Double weight, String dimensions, String recipient);
}
""",

    f"{base_dir}/packages/application/usecase/ListPackagesUseCase.java": """package com.smartship.backend.packages.application.usecase;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import java.util.List;

public interface ListPackagesUseCase {
    List<PackageResponseDto> listAll();
}
""",

    f"{base_dir}/packages/application/usecase/ChangePackageStateUseCase.java": """package com.smartship.backend.packages.application.usecase;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.domain.model.PackageStatus;

public interface ChangePackageStateUseCase {
    PackageResponseDto changeState(String trackingId, PackageStatus newStatus);
}
""",

    f"{base_dir}/packages/application/service/PackageService.java": """package com.smartship.backend.packages.application.service;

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
""",

    # INFRASTRUCTURE
    f"{base_dir}/packages/infrastructure/persistence/entity/PackageEntity.java": """package com.smartship.backend.packages.infrastructure.persistence.entity;

import com.smartship.backend.packages.domain.model.PackageStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "packages")
@Data
@NoArgsConstructor
public class PackageEntity {

    @Id
    @Column(unique = true, nullable = false)
    private String trackingId;

    @Column(nullable = false)
    private Double weight;

    @Column(nullable = false)
    private String dimensions;

    @Column(nullable = false)
    private String recipient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PackageStatus status;
}
""",

    f"{base_dir}/packages/infrastructure/persistence/repository/JpaPackageRepository.java": """package com.smartship.backend.packages.infrastructure.persistence.repository;

import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaPackageRepository extends JpaRepository<PackageEntity, String> {
}
""",

    f"{base_dir}/packages/infrastructure/persistence/mapper/PackagePersistenceMapper.java": """package com.smartship.backend.packages.infrastructure.persistence.mapper;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;

public class PackagePersistenceMapper {

    public static Package toDomain(PackageEntity entity) {
        return new Package(
                entity.getTrackingId(),
                entity.getWeight(),
                entity.getDimensions(),
                entity.getRecipient(),
                entity.getStatus()
        );
    }

    public static PackageEntity toEntity(Package pkg) {
        PackageEntity entity = new PackageEntity();
        entity.setTrackingId(pkg.getTrackingId());
        entity.setWeight(pkg.getWeight());
        entity.setDimensions(pkg.getDimensions());
        entity.setRecipient(pkg.getRecipient());
        entity.setStatus(pkg.getStatus());
        return entity;
    }
}
""",

    f"{base_dir}/packages/infrastructure/persistence/adapter/PackageRepositoryAdapter.java": """package com.smartship.backend.packages.infrastructure.persistence.adapter;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.repository.PackageRepository;
import com.smartship.backend.packages.infrastructure.persistence.mapper.PackagePersistenceMapper;
import com.smartship.backend.packages.infrastructure.persistence.repository.JpaPackageRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class PackageRepositoryAdapter implements PackageRepository {

    private final JpaPackageRepository jpaPackageRepository;

    public PackageRepositoryAdapter(JpaPackageRepository jpaPackageRepository) {
        this.jpaPackageRepository = jpaPackageRepository;
    }

    @Override
    public Package save(Package pkg) {
        return PackagePersistenceMapper.toDomain(
                jpaPackageRepository.save(PackagePersistenceMapper.toEntity(pkg))
        );
    }

    @Override
    public Optional<Package> findByTrackingId(String trackingId) {
        return jpaPackageRepository.findById(trackingId).map(PackagePersistenceMapper::toDomain);
    }

    @Override
    public List<Package> findAll() {
        return jpaPackageRepository.findAll().stream()
                .map(PackagePersistenceMapper::toDomain)
                .collect(Collectors.toList());
    }
}
""",

    f"{base_dir}/packages/infrastructure/config/PackageBeanConfig.java": """package com.smartship.backend.packages.infrastructure.config;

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
""",

    f"{base_dir}/packages/infrastructure/web/dto/request/CreatePackageRequest.java": """package com.smartship.backend.packages.infrastructure.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePackageRequest(
    @NotNull(message = "El peso es obligatorio")
    @Positive(message = "El peso debe ser mayor a 0")
    Double weight,

    @NotBlank(message = "Las dimensiones son obligatorias")
    String dimensions,

    @NotBlank(message = "El destinatario es obligatorio")
    String recipient
) {}
""",

    f"{base_dir}/packages/infrastructure/web/dto/request/ChangeStateRequest.java": """package com.smartship.backend.packages.infrastructure.web.dto.request;

import com.smartship.backend.packages.domain.model.PackageStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStateRequest(
    @NotNull(message = "El nuevo estado es obligatorio")
    PackageStatus status
) {}
""",

    f"{base_dir}/packages/infrastructure/web/controller/PackageController.java": """package com.smartship.backend.packages.infrastructure.web.controller;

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
"""
}

for filepath, content in files.items():
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    with open(filepath, 'w') as f:
        f.write(content)

print("Package feature files generated successfully.")
