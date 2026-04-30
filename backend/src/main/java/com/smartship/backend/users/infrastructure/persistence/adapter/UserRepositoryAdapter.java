package com.smartship.backend.users.infrastructure.persistence.adapter;

import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.domain.repository.UserRepository;
import com.smartship.backend.users.infrastructure.persistence.mapper.UserPersistenceMapper;
import com.smartship.backend.users.infrastructure.persistence.repository.JpaUserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryAdapter implements UserRepository {

    private final JpaUserRepository jpaUserRepository;

    public UserRepositoryAdapter(JpaUserRepository jpaUserRepository) {
        this.jpaUserRepository = jpaUserRepository;
    }

    @Override
    public Optional<User> findById(Long id) {
        return jpaUserRepository.findById(id).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return jpaUserRepository.findByUsername(username).map(UserPersistenceMapper::toDomain);
    }

    @Override
    public Page<User> findAll(Pageable pageable) {
        return jpaUserRepository.findAll(pageable).map(UserPersistenceMapper::toDomain);
    }
}
