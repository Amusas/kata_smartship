package com.smartship.backend.packages.application.usecase;

import com.smartship.backend.packages.application.dto.PackageResponseDto;

public interface CreatePackageUseCase {
    PackageResponseDto createPackage(Double weight, String dimensions, String recipient);
}
