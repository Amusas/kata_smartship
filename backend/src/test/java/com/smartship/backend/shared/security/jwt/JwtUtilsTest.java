package com.smartship.backend.shared.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;

import io.jsonwebtoken.ExpiredJwtException;
import static org.junit.jupiter.api.Assertions.*;

class JwtUtilsTest {

    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        jwtUtils = new JwtUtils();
        ReflectionTestUtils.setField(jwtUtils, "secret", "mySecretKeyForTestingThatIsVeryLongAndSecure");
        ReflectionTestUtils.setField(jwtUtils, "expirationTime", 3600000L); // 1 hour
    }

    @Test
    void generateAndValidateToken() {
        UserDetails user = new User("admin", "pass", Collections.emptyList());
        
        String token = jwtUtils.generateToken(user);
        assertNotNull(token);

        String username = jwtUtils.extractUsername(token);
        assertEquals("admin", username);

        assertTrue(jwtUtils.validateToken(token, user));
    }

    @Test
    void validateTokenReturnsFalseWhenUsernameDoesNotMatch() {
        UserDetails tokenOwner = new User("admin", "pass", Collections.emptyList());
        UserDetails otherUser = new User("repartidor", "pass", Collections.emptyList());

        String token = jwtUtils.generateToken(tokenOwner);

        assertFalse(jwtUtils.validateToken(token, otherUser));
    }

    @Test
    void validateTokenReturnsFalseWhenTokenIsExpired() {
        ReflectionTestUtils.setField(jwtUtils, "expirationTime", -1000L);
        UserDetails user = new User("admin", "pass", Collections.emptyList());

        String token = jwtUtils.generateToken(user);

        assertThrows(ExpiredJwtException.class, () -> jwtUtils.validateToken(token, user));
    }
}
