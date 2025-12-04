package org.example.authservice.service;

import org.example.authservice.domain.User;
import org.example.authservice.dto.request.LoginRequest;
import org.example.authservice.dto.request.RegisterRequest;
import org.example.authservice.dto.response.TokenResponse;
import org.example.authservice.exception.UserNotFoundException;
import org.example.authservice.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepo;
    private final TokenService tokens;
    private final PasswordEncoder passEncoder;

    public AuthService(UserRepository repo, TokenService tokens, PasswordEncoder encoder) {
        this.userRepo = repo;
        this.tokens = tokens;
        this.passEncoder = encoder;
    }

    public TokenResponse register(@RequestBody RegisterRequest req) {
        Optional<User> existingUser = userRepo.findUserByIdentifier(req.getIdentifier());
        if (existingUser.isPresent()) {
            throw new IllegalArgumentException("User already exists");
        }

        User user = new User();
        user.setIdentifier(req.getIdentifier());
        user.setPassword(passEncoder.encode(req.getPassword()));

        User savedUser = userRepo.save(user);

        return new TokenResponse(tokens.generateToken(savedUser));
    }

    //login with passwoed check
    public TokenResponse login(@RequestBody LoginRequest req) {
        User user = userRepo.findUserByIdentifier(req.getIdentifier())
                .orElseThrow(() -> new UserNotFoundException());

        boolean validPswd = passEncoder.matches(req.getPassword(), user.getPassword());
        if (!validPswd) {
            throw new RuntimeException("Invalid password");
        }


        String token = tokens.generateToken(user);
        return new TokenResponse(token);
    }
}
