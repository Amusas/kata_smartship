package com.smartship.backend.users.application.usecase;

import com.smartship.backend.users.application.dto.UserResponseDto;

public interface GetUserByIdUseCase {
    UserResponseDto getUserById(Long id);
}
