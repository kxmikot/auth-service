package org.example.authservice.controller;

import org.example.authservice.dto.request.LoginRequest;
import org.example.authservice.dto.request.RegisterRequest;
import org.example.authservice.dto.response.JSendResponse;
import org.example.authservice.service.AuthService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public JSendResponse register(@RequestBody RegisterRequest req) {
        var tokenResp = service.register(req);

        Map<String, Object> payload = new HashMap<>();
        payload.put("token", tokenResp);

        return JSendResponse.success(payload);
    }

    @PostMapping("/login")
    public JSendResponse login(@RequestBody LoginRequest req) {
        var tokenResp = service.login(req);

        Map<String, Object> payload = new HashMap<>();
        payload.put("token", tokenResp);

        return JSendResponse.success(payload);
    }
}
