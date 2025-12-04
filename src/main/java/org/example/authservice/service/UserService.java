package org.example.authservice.service;

import org.example.authservice.domain.User;
import org.example.authservice.repository.UserRepository;
import org.example.authservice.websocket.AvatarWebSocketHandler;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.socket.WebSocketHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final AvatarWebSocketHandler wsHandler;

    public UserService(UserRepository userRepository,  AvatarWebSocketHandler wsHandler) {
        this.userRepository = userRepository;
        this.wsHandler = wsHandler;
    }

    public void deleteUser() throws IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null) {
            // auth check
            throw new IllegalStateException("No authenticated user found");
        }

        Object principal = auth.getPrincipal();
        if (!(principal instanceof String)) {
            // TODO: consider using a custom UserDetails if needed
            throw new IllegalStateException("Unexpected principal type");
        }

        String identifier = (String) principal;

        Optional<User> userOpt = userRepository.findUserByIdentifier(identifier);
        if (userOpt.isEmpty()) {
            // not exposing details here, just a generic message
            throw new IllegalArgumentException("User not found");
        }

        User user = userOpt.get();

        // invalidate old tokens by bumping version
        Integer ver = user.getTokenVersion();
        if (ver == null) {
            ver = 0;    // safety fallback
        }
        user.setTokenVersion(ver + 1);

        // try deleting avatar if it exists
        String avatar = user.getAvatarUrl();
        if (avatar != null && !avatar.isBlank()) {
            try {
                Files.deleteIfExists(Path.of(avatar));
            } catch (IOException ex) {
                // not stopping deletion just because avatar wasn't removed
                System.out.println("[USER] failed to delete avatar: " + ex.getMessage());
            }
        }
        wsHandler.closeConnectionForUser(identifier);
        userRepository.delete(user);
    }
}
