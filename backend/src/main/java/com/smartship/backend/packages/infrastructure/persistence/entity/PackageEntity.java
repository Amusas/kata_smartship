package com.smartship.backend.packages.infrastructure.persistence.entity;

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
