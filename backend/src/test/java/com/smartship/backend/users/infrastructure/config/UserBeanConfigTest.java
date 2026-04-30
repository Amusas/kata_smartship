package com.smartship.backend.users.infrastructure.config;

import com.smartship.backend.users.application.service.UserService;
import com.smartship.backend.users.domain.repository.UserRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

class UserBeanConfigTest {

    @Test
    void createsUserServiceBean() {
        UserService service = new UserBeanConfig().userService(mock(UserRepository.class));

        assertNotNull(service);
    }
}
