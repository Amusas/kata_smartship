package com.smartship.backend.users.infrastructure.web.controller;

import com.smartship.backend.users.application.dto.UserResponseDto;
import com.smartship.backend.users.application.usecase.GetUserByIdUseCase;
import com.smartship.backend.users.application.usecase.ListUsersUseCase;
import com.smartship.backend.users.domain.model.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

class UserControllerTest {

    @Mock
    private GetUserByIdUseCase getUserByIdUseCase;

    @Mock
    private ListUsersUseCase listUsersUseCase;

    @InjectMocks
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getUser() {
        when(getUserByIdUseCase.getUserById(1L)).thenReturn(new UserResponseDto(1L, "u", Role.ADMINISTRADOR));
        UserResponseDto res = userController.getUser(1L);
        assertEquals("u", res.username());
    }

    @Test
    void listUsers() {
        when(listUsersUseCase.listUsers(any())).thenReturn(new PageImpl<>(Collections.emptyList()));
        Page<UserResponseDto> res = userController.listUsers(PageRequest.of(0, 10));
        assertEquals(0, res.getTotalElements());
    }
}
