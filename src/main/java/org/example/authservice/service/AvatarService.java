package org.example.authservice.service;

import org.example.authservice.domain.User;
import org.example.authservice.repository.UserRepository;
import org.example.authservice.websocket.AvatarWebSocketHandler;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
public class AvatarService {

    private final UserRepository userRepository;
    private final AvatarWebSocketHandler wsHandler;

    public AvatarService(UserRepository userRepository, AvatarWebSocketHandler wsHandler) {
        this.userRepository = userRepository;
        this.wsHandler = wsHandler;
    }

    public String uploadAvatar(MultipartFile file) throws IOException {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (!(principal instanceof String)) {
            throw new IllegalStateException("Invalid principal type");
        }

        String identifier = (String) principal;

        User user = userRepository.findUserByIdentifier(identifier)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // ensure directory exists
        Path dir = Paths.get("/app/uploads");
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        String original = file.getOriginalFilename();
        String safeName = (original != null ? original : "file");
        String newFileName = UUID.randomUUID().toString().substring(0, 8) + "_" + safeName;

        Path fullPath = dir.resolve(newFileName);

        Files.copy(file.getInputStream(), fullPath, StandardCopyOption.REPLACE_EXISTING);

        String publicUrl = "/uploads/" + newFileName;

        // update user record
        user.setAvatarUrl(publicUrl);
        userRepository.save(user);

        Map<String, Object> map = new HashMap<>();
        map.put("event", "avatar_changed");
        map.put("user", identifier);
        map.put("avatar_url", publicUrl);

        String json = "{"
                + "\"event\":\"avatarChanged\","
                + "\"user\":\"" + identifier + "\","
                + "\"avatar\":\"" + publicUrl + "\""
                + "}";

        wsHandler.sendToAll(json);

        return publicUrl;
    }

}
