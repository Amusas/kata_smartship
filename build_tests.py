import os

base_dir = "backend/src/test/java/com/smartship/backend"

files = {

    # ------------------ USERS TESTS ------------------
    f"{base_dir}/users/domain/UserTest.java": """package com.smartship.backend.users.domain;

import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserTest {

    @Test
    void testUserConstructorsAndGettersSetters() {
        User emptyUser = new User();
        assertNull(emptyUser.getId());
        
        User user = new User(1L, "admin", "pass", Role.ADMINISTRADOR);
        assertEquals(1L, user.getId());
        assertEquals("admin", user.getUsername());
        assertEquals("pass", user.getPassword());
        assertEquals(Role.ADMINISTRADOR, user.getRole());
        
        user.setId(2L);
        user.setUsername("rep");
        user.setPassword("newpass");
        user.setRole(Role.REPARTIDOR);
        
        assertEquals(2L, user.getId());
        assertEquals("rep", user.getUsername());
        assertEquals("newpass", user.getPassword());
        assertEquals(Role.REPARTIDOR, user.getRole());
    }
}
""",

    f"{base_dir}/users/application/service/UserServiceTest.java": """package com.smartship.backend.users.application.service;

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
""",

    # ------------------ PACKAGES TESTS ------------------
    f"{base_dir}/packages/domain/PackagesDomainTest.java": """package com.smartship.backend.packages.domain;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PackagesDomainTest {

    @Test
    void testPackageCreation() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.RECIBIDO);
        
        assertEquals("TRK-123", pkg.getTrackingId());
        assertEquals(10.5, pkg.getWeight());
        assertEquals("1x1x1", pkg.getDimensions());
        assertEquals("John", pkg.getRecipient());
        assertEquals(PackageStatus.RECIBIDO, pkg.getStatus());
    }

    @Test
    void testValidTransitions() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.RECIBIDO);
        
        pkg.advanceState(PackageStatus.EN_TRANSITO);
        assertEquals(PackageStatus.EN_TRANSITO, pkg.getStatus());
        
        pkg.advanceState(PackageStatus.ENTREGADO);
        assertEquals(PackageStatus.ENTREGADO, pkg.getStatus());
    }

    @Test
    void testRecibidoToEntregadoDirectly_ThrowsException() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.RECIBIDO);
        
        InvalidPackageStateException ex = assertThrows(InvalidPackageStateException.class, () -> 
            pkg.advanceState(PackageStatus.ENTREGADO)
        );
        
        assertTrue(ex.getMessage().contains("RECIBIDO no puede pasar a ENTREGADO directamente"));
    }

    @Test
    void testEnTransitoToRecibido_ThrowsException() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.EN_TRANSITO);
        
        assertThrows(InvalidPackageStateException.class, () -> 
            pkg.advanceState(PackageStatus.RECIBIDO)
        );
    }

    @Test
    void testEntregadoToAnything_ThrowsException() {
        Package pkg = new Package("TRK-123", 10.5, "1x1x1", "John", PackageStatus.ENTREGADO);
        
        assertThrows(InvalidPackageStateException.class, () -> 
            pkg.advanceState(PackageStatus.EN_TRANSITO)
        );
    }
}
""",

    f"{base_dir}/packages/application/service/PackageServiceTest.java": """package com.smartship.backend.packages.application.service;

import com.smartship.backend.packages.application.dto.PackageResponseDto;
import com.smartship.backend.packages.domain.exception.PackageNotFoundException;
import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.domain.repository.PackageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PackageServiceTest {

    @Mock
    private PackageRepository packageRepository;

    @InjectMocks
    private PackageService packageService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createPackage_Success() {
        when(packageRepository.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

        PackageResponseDto res = packageService.createPackage(15.0, "10x10", "Alice");

        assertNotNull(res.trackingId());
        assertTrue(res.trackingId().startsWith("TRK-"));
        assertEquals(15.0, res.weight());
        assertEquals("10x10", res.dimensions());
        assertEquals("Alice", res.recipient());
        assertEquals(PackageStatus.RECIBIDO, res.status());
    }

    @Test
    void listAllPackages() {
        Package pkg = new Package("TRK-001", 5.0, "1x1", "Bob", PackageStatus.EN_TRANSITO);
        when(packageRepository.findAll()).thenReturn(Collections.singletonList(pkg));

        List<PackageResponseDto> res = packageService.listAll();
        
        assertEquals(1, res.size());
        assertEquals("TRK-001", res.get(0).trackingId());
    }

    @Test
    void changeState_Success() {
        Package pkg = new Package("TRK-001", 5.0, "1x1", "Bob", PackageStatus.RECIBIDO);
        when(packageRepository.findByTrackingId("TRK-001")).thenReturn(Optional.of(pkg));
        when(packageRepository.save(any(Package.class))).thenAnswer(i -> i.getArgument(0));

        PackageResponseDto res = packageService.changeState("TRK-001", PackageStatus.EN_TRANSITO);
        
        assertEquals(PackageStatus.EN_TRANSITO, res.status());
    }

    @Test
    void changeState_PackageNotFound() {
        when(packageRepository.findByTrackingId("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(PackageNotFoundException.class, () -> 
            packageService.changeState("UNKNOWN", PackageStatus.EN_TRANSITO)
        );
    }
}
""",

    # ------------------ SHARED / INFRASTRUCTURE TESTS ------------------
    f"{base_dir}/shared/security/jwt/JwtUtilsTest.java": """package com.smartship.backend.shared.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "secret", "mySecretKeyForTestingThatIsVeryLongAndSecure");
        ReflectionTestUtils.setField(jwtUtils, "expirationTime", 3600000L); // 1 hour
    }

    @Test
    void generateAndValidateToken() {
        UserDetails user = new User("admin", "pass", Collections.emptyList());
        
        String token = jwtUtils.generateToken(user);
        assertNotNull(token);

        String username = jwtUtils.extractUsername(token);
        assertEquals("admin", username);

        assertTrue(jwtUtils.validateToken(token, user));
    }
}
""",

    f"{base_dir}/users/infrastructure/exception/GlobalExceptionHandlerTest.java": """package com.smartship.backend.users.infrastructure.exception;

import com.smartship.backend.packages.domain.exception.InvalidPackageStateException;
import com.smartship.backend.packages.domain.exception.PackageNotFoundException;
import com.smartship.backend.shared.exception.ErrorResponse;
import com.smartship.backend.users.domain.exception.UserNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void testHandleUserNotFound() {
        ResponseEntity<ErrorResponse> res = handler.handleUserNotFound(new UserNotFoundException("User not found"));
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
        assertEquals("User not found", res.getBody().error());
    }

    @Test
    void testHandlePackageNotFound() {
        ResponseEntity<ErrorResponse> res = handler.handlePackageNotFound(new PackageNotFoundException("Pk not found"));
        assertEquals(HttpStatus.NOT_FOUND, res.getStatusCode());
    }

    @Test
    void testHandleInvalidState() {
        ResponseEntity<ErrorResponse> res = handler.handleInvalidPackageState(new InvalidPackageStateException("Invalid state"));
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
    }

    @Test
    void testHandleBadCredentials() {
        ResponseEntity<ErrorResponse> res = handler.handleBadCredentials(new BadCredentialsException("bad creds"));
        assertEquals(HttpStatus.UNAUTHORIZED, res.getStatusCode());
    }

    @Test
    void testHandleGenericException() {
        ResponseEntity<ErrorResponse> res = handler.handleGenericException(new Exception("Unknown"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, res.getStatusCode());
    }

    @Test
    void testHandleValidationException() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("objectName", "field", "error message");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        ResponseEntity<Map<String, String>> res = handler.handleValidationExceptions(ex);
        assertEquals(HttpStatus.BAD_REQUEST, res.getStatusCode());
        assertEquals("error message", res.getBody().get("field"));
    }
}
""",

    # INFRASTRUCTURE MAPPERS TESTS
    f"{base_dir}/packages/infrastructure/persistence/mapper/PackagePersistenceMapperTest.java": """package com.smartship.backend.packages.infrastructure.persistence.mapper;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PackagePersistenceMapperTest {

    @Test
    void testToDomain() {
        PackageEntity entity = new PackageEntity();
        entity.setTrackingId("T1");
        entity.setWeight(1.0);
        entity.setDimensions("1");
        entity.setRecipient("Rec");
        entity.setStatus(PackageStatus.RECIBIDO);

        Package pkg = PackagePersistenceMapper.toDomain(entity);
        assertEquals("T1", pkg.getTrackingId());
        assertEquals(PackageStatus.RECIBIDO, pkg.getStatus());
    }

    @Test
    void testToEntity() {
        Package pkg = new Package("T2", 2.0, "2", "Rec2", PackageStatus.EN_TRANSITO);

        PackageEntity entity = PackagePersistenceMapper.toEntity(pkg);
        assertEquals("T2", entity.getTrackingId());
        assertEquals(PackageStatus.EN_TRANSITO, entity.getStatus());
    }
}
""",

    f"{base_dir}/users/infrastructure/persistence/mapper/UserPersistenceMapperTest.java": """package com.smartship.backend.users.infrastructure.persistence.mapper;

import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.infrastructure.persistence.entity.UserEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserPersistenceMapperTest {

    @Test
    void testToDomain() {
        UserEntity entity = new UserEntity();
        entity.setId(1L);
        entity.setUsername("A");
        entity.setPassword("P");
        entity.setRole(Role.ADMINISTRADOR);

        User user = UserPersistenceMapper.toDomain(entity);
        assertEquals(1L, user.getId());
        assertEquals(Role.ADMINISTRADOR, user.getRole());
    }

    @Test
    void testToEntity() {
        User user = new User(2L, "B", "P2", Role.REPARTIDOR);

        UserEntity entity = UserPersistenceMapper.toEntity(user);
        assertEquals(2L, entity.getId());
        assertEquals(Role.REPARTIDOR, entity.getRole());
    }
}
""",

# REPOSITORIES ADAPTER TESTS
    f"{base_dir}/users/infrastructure/persistence/adapter/UserRepositoryAdapterTest.java": """package com.smartship.backend.users.infrastructure.persistence.adapter;

import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.infrastructure.persistence.entity.UserEntity;
import com.smartship.backend.users.infrastructure.persistence.repository.JpaUserRepository;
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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

class UserRepositoryAdapterTest {

    @Mock
    private JpaUserRepository jpaUserRepository;

    @InjectMocks
    private UserRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindById() {
        UserEntity e = new UserEntity();
        e.setId(1L);
        e.setUsername("u");
        e.setPassword("p");
        e.setRole(Role.ADMINISTRADOR);
        when(jpaUserRepository.findById(1L)).thenReturn(Optional.of(e));

        Optional<User> u = adapter.findById(1L);
        assertTrue(u.isPresent());
        assertEquals("u", u.get().getUsername());
    }

    @Test
    void testFindByUsername() {
        when(jpaUserRepository.findByUsername("none")).thenReturn(Optional.empty());
        Optional<User> u = adapter.findByUsername("none");
        assertTrue(u.isEmpty());
    }

    @Test
    void testFindAll() {
        UserEntity e = new UserEntity();
        e.setId(1L); e.setUsername("u"); e.setPassword("p"); e.setRole(Role.ADMINISTRADOR);
        when(jpaUserRepository.findAll(any(PageRequest.class))).thenReturn(new PageImpl<>(Collections.singletonList(e)));

        Page<User> res = adapter.findAll(PageRequest.of(0, 10));
        assertEquals(1, res.getTotalElements());
    }
}
""",

    f"{base_dir}/packages/infrastructure/persistence/adapter/PackageRepositoryAdapterTest.java": """package com.smartship.backend.packages.infrastructure.persistence.adapter;

import com.smartship.backend.packages.domain.model.Package;
import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import com.smartship.backend.packages.infrastructure.persistence.repository.JpaPackageRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PackageRepositoryAdapterTest {

    @Mock
    private JpaPackageRepository jpaPackageRepository;

    @InjectMocks
    private PackageRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save() {
        Package pkg = new Package("T1", 10.0, "D", "R", PackageStatus.RECIBIDO);
        when(jpaPackageRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        Package saved = adapter.save(pkg);
        assertEquals("T1", saved.getTrackingId());
    }

    @Test
    void findByTrackingId() {
        PackageEntity e = new PackageEntity();
        e.setTrackingId("T1");
        e.setWeight(1.0);
        e.setDimensions("D");
        e.setRecipient("R");
        e.setStatus(PackageStatus.RECIBIDO);
        
        when(jpaPackageRepository.findById("T1")).thenReturn(Optional.of(e));

        Optional<Package> pkg = adapter.findByTrackingId("T1");
        assertTrue(pkg.isPresent());
        assertEquals("T1", pkg.get().getTrackingId());
    }

    @Test
    void findAll() {
        when(jpaPackageRepository.findAll()).thenReturn(Collections.emptyList());
        List<Package> list = adapter.findAll();
        assertTrue(list.isEmpty());
    }
}
"""

}

for filepath, content in files.items():
    os.makedirs(os.path.dirname(filepath), exist_ok=True)
    with open(filepath, 'w') as f:
        f.write(content)

print("Test files generated successfully.")
