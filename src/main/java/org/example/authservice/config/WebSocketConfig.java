package org.example.authservice.config;

import org.example.authservice.websocket.AvatarWebSocketHandler;
import org.example.authservice.websocket.JwtHandshakeInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

// basic websocket conf
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final AvatarWebSocketHandler avatarWebSocketHandler;
    private final JwtHandshakeInterceptor jwtHandshakeInterceptor;

    // constructor
    public WebSocketConfig(AvatarWebSocketHandler avatarWebSocketHandler,  JwtHandshakeInterceptor jwtHandshakeInterceptor) {
        this.avatarWebSocketHandler = avatarWebSocketHandler;
        this.jwtHandshakeInterceptor = jwtHandshakeInterceptor;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        //simple endpoint for avatar upload
        registry.addHandler(avatarWebSocketHandler, "/avatar")
                .addInterceptors(jwtHandshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }
}
