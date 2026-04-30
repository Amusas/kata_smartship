package com.smartship.backend.users.infrastructure.web.controller;

import com.smartship.backend.shared.security.jwt.JwtUtils;
import com.smartship.backend.users.domain.exception.UserNotFoundException;
import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.domain.repository.UserRepository;
import com.smartship.backend.users.infrastructure.web.dto.request.LoginRequest;
import com.smartship.backend.users.infrastructure.web.dto.response.TokenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void login() {
        LoginRequest req = new LoginRequest("u", "p");
        User user = new User(1L, "u", "encoded", Role.ADMINISTRADOR);
        when(userRepository.findByUsername("u")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("p", "encoded")).thenReturn(true);
        when(jwtUtils.generateToken(argThat(details -> details.getUsername().equals("u")))).thenReturn("token");

        ResponseEntity<TokenResponse> res = authController.login(req);
        assertEquals("token", res.getBody().token());
    }

    @Test
    void loginRejectsUnknownUser() {
        LoginRequest req = new LoginRequest("missing", "p");
        when(userRepository.findByUsername("missing")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> authController.login(req));
    }

    @Test
    void loginRejectsInvalidPassword() {
        LoginRequest req = new LoginRequest("u", "bad");
        User user = new User(1L, "u", "encoded", Role.REPARTIDOR);
        when(userRepository.findByUsername("u")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("bad", "encoded")).thenReturn(false);

        assertThrows(BadCredentialsException.class, () -> authController.login(req));
    }
}
