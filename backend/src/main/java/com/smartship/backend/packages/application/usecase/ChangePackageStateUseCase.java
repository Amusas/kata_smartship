package com.smartship.backend.packages.application.usecase;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.domain.model.PackageStatus;

public interface ChangePackageStateUseCase {
    PackageResponseDto changeState(String trackingId, PackageStatus newStatus);
}
