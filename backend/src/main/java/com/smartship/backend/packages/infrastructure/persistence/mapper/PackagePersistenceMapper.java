package com.smartship.backend.packages.infrastructure.persistence.mapper;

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
