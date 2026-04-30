package com.smartship.backend.users.infrastructure.persistence.mapper;

import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.infrastructure.persistence.entity.UserEntity;

public class UserPersistenceMapper {
    public static User toDomain(UserEntity entity) {
        return new User(entity.getId(), entity.getUsername(), entity.getPassword(), entity.getRole());
    }
    
    public static UserEntity toEntity(User user) {
        UserEntity entity = new UserEntity();
        entity.setId(user.getId());
        entity.setUsername(user.getUsername());
        entity.setPassword(user.getPassword());
        entity.setRole(user.getRole());
        return entity;
    }
}
