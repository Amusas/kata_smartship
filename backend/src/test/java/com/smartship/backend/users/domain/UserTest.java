package com.smartship.backend.users.domain;

import com.smartship.backend.users.domain.model.Role;
import com.smartship.backend.users.domain.model.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class UserTest {

    @Test
    void testUserConstructorsAndGettersSetters() {
        User emptyUser = new User();
        assertNull(emptyUser.getId());
        
        User user = new User(1L, "admin", "pass", Role.ADMINISTRADOR);
        assertEquals(1L, user.getId());
        assertEquals("admin", user.getUsername());
        assertEquals("pass", user.getPassword());
        assertEquals(Role.ADMINISTRADOR, user.getRole());
        
        user.setId(2L);
        user.setUsername("rep");
        user.setPassword("newpass");
        user.setRole(Role.REPARTIDOR);
        
        assertEquals(2L, user.getId());
        assertEquals("rep", user.getUsername());
        assertEquals("newpass", user.getPassword());
        assertEquals(Role.REPARTIDOR, user.getRole());
    }
}
