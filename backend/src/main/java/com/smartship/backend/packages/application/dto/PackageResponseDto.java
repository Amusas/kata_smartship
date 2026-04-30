package com.smartship.backend.packages.application.dto;

import com.smartship.backend.packages.domain.model.PackageStatus;

public record PackageResponseDto(
    String trackingId,
    Double weight,
    String dimensions,
    String recipient,
    PackageStatus status
) {}
