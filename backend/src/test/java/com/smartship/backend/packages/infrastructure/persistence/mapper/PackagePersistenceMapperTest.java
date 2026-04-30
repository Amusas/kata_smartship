package com.smartship.backend.packages.infrastructure.persistence.mapper;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PackagePersistenceMapperTest {

    @Test
    void testToDomain() {
        PackageEntity entity = new PackageEntity();
        entity.setTrackingId("T1");
        entity.setWeight(1.0);
        entity.setDimensions("1");
        entity.setRecipient("Rec");
        entity.setStatus(PackageStatus.RECIBIDO);

        Package pkg = PackagePersistenceMapper.toDomain(entity);
        assertEquals("T1", pkg.getTrackingId());
        assertEquals(PackageStatus.RECIBIDO, pkg.getStatus());
    }

    @Test
    void testToEntity() {
        Package pkg = new Package("T2", 2.0, "2", "Rec2", PackageStatus.EN_TRANSITO);

        PackageEntity entity = PackagePersistenceMapper.toEntity(pkg);
        assertEquals("T2", entity.getTrackingId());
        assertEquals(PackageStatus.EN_TRANSITO, entity.getStatus());
    }
}
