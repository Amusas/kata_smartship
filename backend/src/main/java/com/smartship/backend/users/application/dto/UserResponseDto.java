package com.smartship.backend.users.application.dto;

import com.smartship.backend.users.domain.model.Role;

public record UserResponseDto(
    Long id,
    String username,
    Role role
) {}
