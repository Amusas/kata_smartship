package com.smartship.backend.packages.infrastructure.web.dto.request;

import com.smartship.backend.packages.domain.model.PackageStatus;
import jakarta.validation.constraints.NotNull;

public record ChangeStateRequest(
    @NotNull(message = "El nuevo estado es obligatorio")
    PackageStatus status
) {}
