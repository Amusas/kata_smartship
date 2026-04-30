package com.smartship.backend.users.infrastructure.config;

import com.smartship.backend.users.application.service.UserService;
import com.smartship.backend.users.domain.repository.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserBeanConfig {

    @Bean
    public UserService userService(UserRepository userRepository) {
        return new UserService(userRepository);
    }
}
