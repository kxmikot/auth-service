package org.example.authservice.websocket;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

// avatar update websocket handler
@Component
public class AvatarWebSocketHandler extends TextWebSocketHandler {

    // sometimes easier to debug with hashset that wraped in "synchronizedSet"
    private final Set<WebSocketSession> sessions = java.util.Collections.synchronizedSet(new HashSet<>());

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);

        // info about ws connection to see that all is working
        Object idAttr = session.getAttributes().get("identifier");
        System.out.println("[WS] connected: " + session.getId() +
                " user=" + (idAttr != null ? idAttr : "unknown"));
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session,  CloseStatus status) {
        sessions.remove(session);
        //status will help for debugging
        System.out.println("WS disconnected: " + session.getId() + " (" + status + ")");
    }

    // connection closing, i used it in userDelete method
    public void closeConnectionForUser(String identifier) {
        synchronized (sessions) {
            for (WebSocketSession session : sessions) {
                Object idAttr = session.getAttributes().get("identifier");
                if (idAttr != null && idAttr.equals(identifier)) {
                    try {
                        session.close();
                        System.out.println("WS closed: " + session.getId() + " (" + identifier + ")");
                    } catch (Exception e) {
                        System.out.println("WS failed closing session: " + e.getMessage());
                    }
                }
            }
        }
    }

    //broadcast to all open sessions
    public void sendToAll(String json) {
        synchronized (sessions) {
            for (WebSocketSession session : sessions) {
                try {
                    session.sendMessage(new TextMessage(json));
                } catch (Exception e) {
                    System.out.println("WS failed sending message: " + e.getMessage());
                }
            }
        }
    }
}
