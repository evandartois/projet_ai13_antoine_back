package com.example.chatappback.websocket;

import com.example.chatappback.websocket.dto.ChatMessage;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.Instant;
import java.util.*;

public class ChatWebSocketHandler extends TextWebSocketHandler {

    private final Map<String, List<WebSocketSession>> canalSessions = new HashMap<>();
    private final Set<String> sessionsConnectees = Collections.synchronizedSet(new HashSet<>());
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String canalId = getParam(session, "canalId");
        String username = getParam(session, "username");

        if (canalId != null && username != null) {
            synchronized (canalSessions) {
                canalSessions.computeIfAbsent(canalId, k -> new ArrayList<>()).add(session);
            }

            // Envoyer le message CONNECTED une seule fois par session WebSocket
            if (sessionsConnectees.add(session.getId())) {
                ChatMessage confirmation = new ChatMessage();
                confirmation.setSender(username);
                //confirmation.setContent(username +" a rejoint le salon .");
                confirmation.setCanalId(canalId);
                confirmation.setTimestamp(Instant.now().toString());
                confirmation.setType("JOIN");

                try {
                    session.sendMessage(new TextMessage(objectMapper.writeValueAsString(confirmation)));
                } catch (IOException e) {
                    System.err.println("Erreur lors de l’envoi du message CONNECTED : " + e.getMessage());
                }

                System.out.println("CONNECTED envoyé pour session : " + session.getId());
            }
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        try {
            ChatMessage msg = objectMapper.readValue(message.getPayload(), ChatMessage.class);
            System.out.println("Message reçu (" + msg.getType() + ") de " + msg.getSender() + " : " + msg.getContent());

            String canalId = msg.getCanalId();
            if (canalId != null) {
                List<WebSocketSession> sessions;
                synchronized (canalSessions) {
                    sessions = canalSessions.getOrDefault(canalId, Collections.emptyList());
                }

                String jsonMessage = objectMapper.writeValueAsString(msg);
                for (WebSocketSession s : sessions) {
                    if (s.isOpen()) {
                        s.sendMessage(new TextMessage(jsonMessage));
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur de traitement du message : " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String canalId = getParam(session, "canalId");
        String username = getParam(session, "username");

        if (canalId != null && username != null) {
            synchronized (canalSessions) {
                canalSessions.computeIfPresent(canalId, (k, list) -> {
                    list.remove(session);
                    return list.isEmpty() ? null : list;
                });
            }

            sessionsConnectees.remove(session.getId());

            // Envoie un message LEAVE
            ChatMessage leaveMessage = new ChatMessage();
            leaveMessage.setSender(username);
            leaveMessage.setCanalId(canalId);
            leaveMessage.setType("LEAVE");
            leaveMessage.setTimestamp(Instant.now().toString());
            leaveMessage.setContent(username + " a quitté le salon.");

            try {
                String json = objectMapper.writeValueAsString(leaveMessage);
                List<WebSocketSession> sessions;
                synchronized (canalSessions) {
                    sessions = canalSessions.getOrDefault(canalId, Collections.emptyList());
                }

                for (WebSocketSession s : sessions) {
                    if (s.isOpen()) {
                        s.sendMessage(new TextMessage(json));
                    }
                }

                System.out.println(username + " a quitté le salon " + canalId);
            } catch (IOException e) {
                System.err.println("Erreur lors de l’envoi du message LEAVE : " + e.getMessage());
            }
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.err.println("Erreur WebSocket : " + exception.getMessage());
        exception.printStackTrace();

        try {
            session.close(CloseStatus.SERVER_ERROR);
        } catch (IOException e) {
            System.err.println("Erreur lors de la fermeture de session après transport error : " + e.getMessage());
        }
    }

    private String getParam(WebSocketSession session, String key) {
        return Optional.ofNullable(session.getUri())
                .map(uri -> uri.getQuery())
                .map(query -> Arrays.stream(query.split("&"))
                        .map(p -> p.split("="))
                        .filter(arr -> arr.length == 2 && arr[0].equals(key))
                        .map(arr -> arr[1])
                        .findFirst()
                        .orElse(null))
                .orElse(null);
    }
}
