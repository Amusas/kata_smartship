package com.smartship.backend.users.application.service;

import com.smartship.backend.users.application.dto.UserResponseDto;
import com.smartship.backend.users.application.usecase.GetUserByIdUseCase;
import com.smartship.backend.users.application.usecase.ListUsersUseCase;
import com.smartship.backend.users.domain.exception.UserNotFoundException;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.domain.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public class UserService implements GetUserByIdUseCase, ListUsersUseCase {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponseDto getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("No user found with ID: " + id));
        return new UserResponseDto(user.getId(), user.getUsername(), user.getRole());
    }

    @Override
    public Page<UserResponseDto> listUsers(Pageable pageable) {
        return userRepository.findAll(pageable)
                .map(user -> new UserResponseDto(user.getId(), user.getUsername(), user.getRole()));
    }
}
