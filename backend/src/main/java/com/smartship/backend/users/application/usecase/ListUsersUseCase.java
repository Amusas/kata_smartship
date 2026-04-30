package com.smartship.backend.users.application.usecase;

import com.smartship.backend.users.application.dto.UserResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ListUsersUseCase {
    Page<UserResponseDto> listUsers(Pageable pageable);
}
