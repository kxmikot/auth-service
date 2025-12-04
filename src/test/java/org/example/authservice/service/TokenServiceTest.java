package org.example.authservice.service;

import io.jsonwebtoken.Claims;
import org.example.authservice.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void init() throws  Exception {
        tokenService = new TokenService();

        Field secretField = TokenService.class.getDeclaredField("secret");
        secretField.setAccessible(true);
        secretField.set(tokenService, "my-super-long-test-secret-key-1234567890");

        Field expField = TokenService.class.getDeclaredField("expiration");
        expField.setAccessible(true);
        expField.set(tokenService, 3600000L);
    }

    @Test
    void generateToken_shouldContainIdentifierAndVersion() {
        User user = new User();
        user.setIdentifier("test");
        user.setTokenVersion(2);

        String token = tokenService.generateToken(user);
        assertNotNull(token);

        Claims claims = tokenService.parse(token);

        assertEquals("test", claims.getSubject());
        assertEquals(2, claims.get("version", Integer.class));
    }
}
