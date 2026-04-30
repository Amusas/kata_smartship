package com.smartship.backend.users.infrastructure.config;

import com.smartship.backend.packages.domain.model.PackageStatus;
import com.smartship.backend.packages.infrastructure.persistence.entity.PackageEntity;
import com.smartship.backend.packages.infrastructure.persistence.repository.JpaPackageRepository;
import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.infrastructure.persistence.entity.UserEntity;
import com.smartship.backend.users.infrastructure.persistence.repository.JpaUserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final JpaUserRepository userRepository;
    private final JpaPackageRepository packageRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            JpaUserRepository userRepository,
            JpaPackageRepository packageRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.packageRepository = packageRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        createUserIfMissing("admin", "admin123", Role.ADMINISTRADOR);
        createUserIfMissing("repartidor", "repartidor123", Role.REPARTIDOR);

        createPackageIfMissing("TRK-DEMO-001", 2.4, "30x20x10", "Ana Torres", PackageStatus.RECIBIDO);
        createPackageIfMissing("TRK-DEMO-002", 5.8, "45x35x25", "Carlos Perez", PackageStatus.RECIBIDO);
        createPackageIfMissing("TRK-DEMO-003", 1.2, "20x15x8", "Maria Gomez", PackageStatus.EN_TRANSITO);
        createPackageIfMissing("TRK-DEMO-004", 12.0, "60x40x35", "Luis Martinez", PackageStatus.EN_TRANSITO);
        createPackageIfMissing("TRK-DEMO-005", 0.9, "15x10x5", "Sofia Rodriguez", PackageStatus.ENTREGADO);

        log.info("Demo data initialization completed.");
    }

    private void createUserIfMissing(String username, String password, Role role) {
        if (userRepository.findByUsername(username).isPresent()) {
            return;
        }

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        userRepository.save(user);
        log.info("Created demo user: {}", username);
    }

    private void createPackageIfMissing(
            String trackingId,
            Double weight,
            String dimensions,
            String recipient,
            PackageStatus status
    ) {
        if (packageRepository.existsById(trackingId)) {
            return;
        }

        PackageEntity pkg = new PackageEntity();
        pkg.setTrackingId(trackingId);
        pkg.setWeight(weight);
        pkg.setDimensions(dimensions);
        pkg.setRecipient(recipient);
        pkg.setStatus(status);
        packageRepository.save(pkg);
        log.info("Created demo package: {}", trackingId);
    }
}
