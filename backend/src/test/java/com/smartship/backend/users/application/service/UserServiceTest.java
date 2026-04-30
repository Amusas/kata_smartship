package com.smartship.backend.users.application.service;

import com.smartship.backend.users.application.dto.UserResponseDto;
import com.smartship.backend.users.domain.exception.UserNotFoundException;
import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getUserById_Success() {
        User user = new User(1L, "test", "pass", Role.REPARTIDOR);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDto dto = userService.getUserById(1L);
        
        assertEquals(1L, dto.id());
        assertEquals("test", dto.username());
        assertEquals(Role.REPARTIDOR, dto.role());
    }

    @Test
    void getUserById_ThrowsNotFound() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(1L));
    }

    @Test
    void listUsers_ReturnsPage() {
        User user = new User(1L, "test", "pass", Role.REPARTIDOR);
        Page<User> page = new PageImpl<>(Collections.singletonList(user));
        when(userRepository.findAll(any())).thenReturn(page);

        Page<UserResponseDto> result = userService.listUsers(PageRequest.of(0, 10));
        
        assertEquals(1, result.getTotalElements());
        assertEquals("test", result.getContent().get(0).username());
    }
}
