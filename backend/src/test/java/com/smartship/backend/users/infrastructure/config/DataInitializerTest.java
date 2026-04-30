package com.smartship.backend.users.infrastructure.config;

import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import com.smartship.backend.packages.infrastructure.persistence.repository.JpaPackageRepository;
import com.smartship.backend.users.infrastructure.persistence.entity.UserEntity;
import com.smartship.backend.users.infrastructure.persistence.repository.JpaUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DataInitializerTest {

    private final JpaUserRepository userRepository = mock(JpaUserRepository.class);
    private final JpaPackageRepository packageRepository = mock(JpaPackageRepository.class);
    private final PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
    private final DataInitializer initializer = new DataInitializer(userRepository, packageRepository, passwordEncoder);

    @Test
    void createsDemoUsersAndPackagesWhenMissing() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.empty());
        when(packageRepository.existsById(anyString())).thenReturn(false);
        when(passwordEncoder.encode(anyString())).thenReturn("encoded");

        initializer.run();

        verify(userRepository, times(2)).save(any(UserEntity.class));
        verify(packageRepository, times(5)).save(any(PackageEntity.class));
        verify(passwordEncoder).encode("admin123");
        verify(passwordEncoder).encode("repartidor123");
    }

    @Test
    void doesNotDuplicateDemoDataWhenAlreadyPresent() {
        when(userRepository.findByUsername(anyString())).thenReturn(Optional.of(new UserEntity()));
        when(packageRepository.existsById(anyString())).thenReturn(true);

        initializer.run();

        verify(userRepository, never()).save(any(UserEntity.class));
        verify(packageRepository, never()).save(any(PackageEntity.class));
        verifyNoInteractions(passwordEncoder);
    }
}
