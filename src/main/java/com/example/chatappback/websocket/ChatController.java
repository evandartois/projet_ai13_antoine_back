// AudioUploadController.java
package com.example.chatappback.websocket;

import com.example.chatappback.websocket.dto.ChatMessage;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("api/websocket")
public class ChatController {

    /*
        Ce contrôleur gère les messages de chat via WebSocket.
        Il utilise SimpMessagingTemplate pour envoyer des messages aux clients connectés.
        Les messages sont envoyés à un topic spécifique au canal de chat.
     */
    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /*
        Méthode pour envoyer un message de chat.
        Elle est mappée à l'URL "/chat.sendMessage" et attend un objet ChatMessage en payload.
        Le message est ensuite envoyé à tous les abonnés du topic correspondant au canal.
     */
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage) {
        System.out.println("Message reçu : " + chatMessage.getContent());
        // Envoie à un topic spécifique au canal
        String destination = "/topic/canal/" + chatMessage.getCanalId();
        messagingTemplate.convertAndSend(destination, chatMessage);
    }
}

