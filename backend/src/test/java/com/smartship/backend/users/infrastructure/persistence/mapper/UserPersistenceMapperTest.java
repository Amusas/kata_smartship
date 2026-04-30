package com.smartship.backend.users.infrastructure.persistence.mapper;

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
