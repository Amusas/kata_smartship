import os

base_dir = "backend/src/test/java/com/smartship/backend"

files = {
    # CONTROLLERS TESTS
    f"{base_dir}/packages/infrastructure/web/controller/PackageControllerTest.java": """package com.smartship.backend.packages.infrastructure.web.controller;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.application.usecase.ChangePackageStateUseCase;
import com.smartship.backend.packages.application.usecase.CreatePackageUseCase;
import com.smartship.backend.packages.application.usecase.ListPackagesUseCase;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.infrastructure.web.dto.request.ChangeStateRequest;
import com.smartship.backend.packages.infrastructure.web.dto.request.CreatePackageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class PackageControllerTest {

    @Mock
    private CreatePackageUseCase createPackageUseCase;

    @Mock
    private ListPackagesUseCase listPackagesUseCase;

    @Mock
    private ChangePackageStateUseCase changePackageStateUseCase;

    @InjectMocks
    private PackageController packageController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPackage() {
        CreatePackageRequest req = new CreatePackageRequest(1.0, "1", "A");
        PackageResponseDto resDto = new PackageResponseDto("T1", 1.0, "1", "A", PackageStatus.RECIBIDO);
        when(createPackageUseCase.createPackage(1.0, "1", "A")).thenReturn(resDto);

        ResponseEntity<PackageResponseDto> response = packageController.createPackage(req);
        assertEquals(201, response.getStatusCode().value());
        assertEquals("T1", response.getBody().trackingId());
    }

    @Test
    void listPackages() {
        when(listPackagesUseCase.listAll()).thenReturn(Collections.emptyList());
        ResponseEntity<List<PackageResponseDto>> res = packageController.listPackages();
        assertEquals(200, res.getStatusCode().value());
        assertEquals(0, res.getBody().size());
    }

    @Test
    void changeState() {
        ChangeStateRequest req = new ChangeStateRequest(PackageStatus.EN_TRANSITO);
        PackageResponseDto resDto = new PackageResponseDto("T1", 1.0, "1", "A", PackageStatus.EN_TRANSITO);
        when(changePackageStateUseCase.changeState("T1", PackageStatus.EN_TRANSITO)).thenReturn(resDto);

        ResponseEntity<PackageResponseDto> response = packageController.changeState("T1", req);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(PackageStatus.EN_TRANSITO, response.getBody().status());
    }
}
""",

    f"{base_dir}/users/infrastructure/web/controller/UserControllerTest.java": """package com.smartship.backend.users.infrastructure.web.controller;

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
""",

    f"{base_dir}/users/infrastructure/web/controller/AuthControllerTest.java": """package com.smartship.backend.users.infrastructure.web.controller;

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
""",

    f"{base_dir}/shared/security/jwt/JwtAuthFilterTest.java": """package com.smartship.backend.shared.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.Collections;

import static org.mockito.Mockito.*;

class JwtAuthFilterTest {

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private UserDetailsService userDetailsService;

    @InjectMocks
    private JwtAuthFilter jwtAuthFilter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void doFilterInternal_Success() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain filterChain = mock(FilterChain.class);

        when(request.getHeader("Authorization")).thenReturn("Bearer token123");
        when(jwtUtils.extractUsername("token123")).thenReturn("user");
        
        UserDetails ud = new User("user", "pass", Collections.emptyList());
        when(userDetailsService.loadUserByUsername("user")).thenReturn(ud);
        when(jwtUtils.validateToken("token123", ud)).thenReturn(true);

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
    }
    
    @Test
    void doFilterInternal_NoHeader() throws Exception {
        HttpServletRequest request = mock(HttpServletRequest.class);
        HttpServletResponse response = mock(HttpServletResponse.class);
        FilterChain filterChain = mock(FilterChain.class);

        when(request.getHeader("Authorization")).thenReturn(null);

        jwtAuthFilter.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(jwtUtils);
    }
}
""",

    f"{base_dir}/shared/security/service/CustomUserDetailsServiceTest.java": """package com.smartship.backend.shared.security.service;

import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void loadUserByUsername_Success() {
        User user = new User(1L, "admin", "p", Role.ADMINISTRADOR);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        UserDetails res = service.loadUserByUsername("admin");
        assertEquals("admin", res.getUsername());
        assertEquals("ROLE_ADMINISTRADOR", res.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void loadUserByUsername_NotFound() {
        when(userRepository.findByUsername("none")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("none"));
    }
}
""",
    
    f"{base_dir}/shared/exception/ErrorResponseTest.java": """package com.smartship.backend.shared.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorResponseTest {
    @Test
    void recordTest() {
        ErrorResponse er = new ErrorResponse("e");
        assertEquals("e", er.error());
    }
}
"""
}

for filepath, content in files.items():
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    with open(filepath, 'w') as f:
        f.write(content)

print("More tests generated")
