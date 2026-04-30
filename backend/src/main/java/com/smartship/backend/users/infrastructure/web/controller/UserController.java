package com.smartship.backend.users.infrastructure.web.controller;

import com.smartship.backend.users.application.dto.UserResponseDto;
import com.smartship.backend.users.application.usecase.GetUserByIdUseCase;
import com.smartship.backend.users.application.usecase.ListUsersUseCase;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@Slf4j
public class UserController {
    
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final ListUsersUseCase listUsersUseCase;

    public UserController(GetUserByIdUseCase getUserByIdUseCase, ListUsersUseCase listUsersUseCase) {
        this.getUserByIdUseCase = getUserByIdUseCase;
        this.listUsersUseCase = listUsersUseCase;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public UserResponseDto getUser(@PathVariable Long id) {
        log.info("Request to get user by id: {}", id);
        return getUserByIdUseCase.getUserById(id);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public Page<UserResponseDto> listUsers(Pageable pageable) {
        log.info("Request to list users");
        return listUsersUseCase.listUsers(pageable);
    }
}
