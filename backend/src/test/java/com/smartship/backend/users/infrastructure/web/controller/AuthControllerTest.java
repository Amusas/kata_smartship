package com.smartship.backend.users.infrastructure.web.controller;

import com.smartship.backend.shared.security.jwt.JwtUtils;
import com.smartship.backend.users.infrastructure.web.dto.request.LoginRequest;
import com.smartship.backend.users.infrastructure.web.dto.response.TokenResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private AuthController authController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void login() {
        LoginRequest req = new LoginRequest("u", "p");
        Authentication auth = mock(Authentication.class);
        org.springframework.security.core.userdetails.User u = new org.springframework.security.core.userdetails.User(
            "u", "p", java.util.Collections.emptyList()
        );
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(auth);
        when(auth.getPrincipal()).thenReturn(u);
        when(jwtUtils.generateToken(u)).thenReturn("token");

        ResponseEntity<TokenResponse> res = authController.login(req);
        assertEquals("token", res.getBody().token());
    }
}
