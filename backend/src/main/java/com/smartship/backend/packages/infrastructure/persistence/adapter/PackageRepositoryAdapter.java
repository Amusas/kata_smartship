package com.smartship.backend.packages.infrastructure.persistence.adapter;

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
