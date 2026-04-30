package com.smartship.backend.packages.application.usecase;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import java.util.List;

public interface ListPackagesUseCase {
    List<PackageResponseDto> listAll();
}
