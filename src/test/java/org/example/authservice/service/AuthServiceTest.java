package org.example.authservice.service;

import org.example.authservice.domain.User;
import org.example.authservice.dto.request.LoginRequest;
import org.example.authservice.exception.UserNotFoundException;
import org.example.authservice.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

public class AuthServiceTest {
    private UserRepository userRepo;
    private TokenService tokenService;
    private PasswordEncoder encoder;
    private AuthService authService;

    @BeforeEach
    void init() {
        userRepo = mock(UserRepository.class);
        tokenService = mock(TokenService.class);
        encoder = mock(PasswordEncoder.class);

        authService = new AuthService(userRepo, tokenService, encoder);
    }

    @Test
    void login_shouldReturnToken_whenCredentialsAreValid() {
        User user = new User();
        user.setIdentifier("test");
        user.setPassword("encoded");

        when(userRepo.findUserByIdentifier("test")).thenReturn(Optional.of(user));
        when(encoder.matches("testPass", "encoded")).thenReturn(true);
        when(tokenService.generateToken(user)).thenReturn("TOKEN");

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setIdentifier("test");
        loginRequest.setPassword("testPass");

        var resp = authService.login(loginRequest);

        assertEquals("TOKEN", resp.getToken());
    }

    @Test
    void login_shouldThrow_whenPasswordIsNotValid() {
        User user = new User();
        user.setIdentifier("test");
        user.setPassword("encoded");

        when(userRepo.findUserByIdentifier("test")).thenReturn(Optional.of(user));
        when(encoder.matches("wrong", "encoded")).thenReturn(false);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setIdentifier("test");
        loginRequest.setPassword("wrong");

        assertThrows(RuntimeException.class, () -> authService.login(loginRequest));
    }

    @Test
    void login_shouldThrow_whenUserMissing() {
        when(userRepo.findUserByIdentifier("ghost")).thenReturn(Optional.empty());

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setIdentifier("ghost");

        assertThrows(UserNotFoundException.class, () -> authService.login(loginRequest));
    }
}