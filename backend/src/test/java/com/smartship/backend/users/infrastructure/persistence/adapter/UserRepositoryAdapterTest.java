package com.smartship.backend.users.infrastructure.persistence.adapter;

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
