package com.smartship.backend.packages.domain.repository;

import com.smartship.backend.packages.domain.model.Package;
import java.util.List;
import java.util.Optional;

public interface PackageRepository {
    Package save(Package pkg);
    Optional<Package> findByTrackingId(String trackingId);
    List<Package> findAll();
}
