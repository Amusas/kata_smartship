package com.smartship.backend.packages.infrastructure.web.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreatePackageRequest(
    @NotNull(message = "El peso es obligatorio")
    @Positive(message = "El peso debe ser mayor a 0")
    Double weight,

    @NotBlank(message = "Las dimensiones son obligatorias")
    String dimensions,

    @NotBlank(message = "El destinatario es obligatorio")
    String recipient
) {}
