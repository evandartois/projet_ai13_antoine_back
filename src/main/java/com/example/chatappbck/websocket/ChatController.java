// ChatController.java
package com.example.chatappbck.websocket;

import com.example.chatappbck.websocket.dto.ChatMessage;
import org.springframework.messaging.handler.annotation.*;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("api/websocket")
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;

    public ChatController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    // Endpoint où le client envoie ses messages
    @MessageMapping("/chat.sendMessage")
    public void sendMessage(@Payload ChatMessage chatMessage) {
        // Envoie à un topic spécifique au canal
        String destination = "/topic/canal/" + chatMessage.getCanalId();
        messagingTemplate.convertAndSend(destination, chatMessage);
    }
}
