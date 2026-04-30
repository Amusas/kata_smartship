package com.smartship.backend.users.infrastructure.web.controller;

import com.smartship.backend.shared.security.jwt.JwtUtils;
import com.smartship.backend.users.domain.exception.UserNotFoundException;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.domain.repository.UserRepository;
import com.smartship.backend.users.infrastructure.web.dto.request.LoginRequest;
import com.smartship.backend.users.infrastructure.web.dto.response.TokenResponse;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {
    
    private final JwtUtils jwtUtils;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(
            JwtUtils jwtUtils,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.jwtUtils = jwtUtils;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Authentication attempt for user: {}", request.username());
        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UserNotFoundException("Usuario no encontrado."));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Contraseña inválida.");
        }

        UserDetails userDetails = new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        String token = jwtUtils.generateToken(userDetails);
        
        return ResponseEntity.ok(new TokenResponse(token));
    }
}
