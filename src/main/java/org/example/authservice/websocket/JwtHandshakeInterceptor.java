package org.example.authservice.websocket;

import lombok.RequiredArgsConstructor;
import org.example.authservice.service.TokenService;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@Component
public class JwtHandshakeInterceptor implements HandshakeInterceptor {

    private final TokenService tokenService;

    public JwtHandshakeInterceptor(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    public boolean beforeHandshake(ServerHttpRequest req, ServerHttpResponse res, WebSocketHandler handler, Map<String, Object> attr) {
        String token = UriComponentsBuilder.fromUri(req.getURI())
                .build()
                .getQueryParams()
                .getFirst("token");

        if (token == null || token.trim().isEmpty()) {
            System.out.println("WS reject: missing token");
            return false;
        }

        try {
            var pars = tokenService.parse(token);
            String userId = pars.getSubject();

            // here we're keeping only identifier
            attr.put("identifier", userId);
            return true;
        } catch (Exception e) {
            System.out.println("WS reject: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void afterHandshake(ServerHttpRequest req, ServerHttpResponse res, WebSocketHandler handler, Exception ex) {
        // nothing after handshake
    }
}
