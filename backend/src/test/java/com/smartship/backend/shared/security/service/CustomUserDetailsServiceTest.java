package com.smartship.backend.shared.security.service;

import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import com.smartship.backend.users.domain.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void loadUserByUsername_Success() {
        User user = new User(1L, "admin", "p", Role.ADMINISTRADOR);
        when(userRepository.findByUsername("admin")).thenReturn(Optional.of(user));

        UserDetails res = service.loadUserByUsername("admin");
        assertEquals("admin", res.getUsername());
        assertEquals("ROLE_ADMINISTRADOR", res.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void loadUserByUsername_NotFound() {
        when(userRepository.findByUsername("none")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("none"));
    }
}
