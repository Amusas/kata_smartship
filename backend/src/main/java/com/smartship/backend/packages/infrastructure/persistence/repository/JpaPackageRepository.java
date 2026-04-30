package com.smartship.backend.packages.infrastructure.persistence.repository;

import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaPackageRepository extends JpaRepository<PackageEntity, String> {
}
