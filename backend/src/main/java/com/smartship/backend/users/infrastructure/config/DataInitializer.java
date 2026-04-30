package com.smartship.backend.users.infrastructure.config;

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
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(JpaUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            log.info("Populating database with initial users...");
            
            UserEntity admin = new UserEntity();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMINISTRADOR);
            userRepository.save(admin);

            UserEntity repartidor = new UserEntity();
            repartidor.setUsername("repartidor");
            repartidor.setPassword(passwordEncoder.encode("repartidor123"));
            repartidor.setRole(Role.REPARTIDOR);
            userRepository.save(repartidor);
            
            log.info("Default users generated successfully.");
        }
    }
}
