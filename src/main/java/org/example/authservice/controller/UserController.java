package org.example.authservice.controller;

import org.example.authservice.dto.response.JSendResponse;
import org.example.authservice.service.AvatarService;
import org.example.authservice.service.UserService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final AvatarService avatarService;

    public UserController(UserService userService, AvatarService avatarService) {
        this.userService = userService;
        this.avatarService = avatarService;
    }

    // very simple, no extra validation
    @PostMapping("/avatar")
    public JSendResponse uploadAvatar(@RequestParam("file") MultipartFile file) throws IOException {
        String url = avatarService.uploadAvatar(file);

        Map<String, Object> payload = new HashMap<>();
        payload.put("AvaUrl", url);

        return JSendResponse.success(payload);
    }


    // TODO: maybe this should return more detailed info
    @DeleteMapping("/delete")
    public JSendResponse delete() throws IOException {
        userService.deleteUser();

        Map<String, Object> payload = new HashMap<>();
        payload.put("deleted", true);

        return JSendResponse.success(payload);
    }
}
