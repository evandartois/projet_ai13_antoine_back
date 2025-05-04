// ChatMessage.java
package com.example.chatappback.websocket.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ChatMessage {
    // Getters et setters
    private String sender;
    private String content;
    private String canalId; // ID du salon de chat

    public ChatMessage() {}

    public ChatMessage(String sender, String content, String canalId) {
        this.sender = sender;
        this.content = content;
        this.canalId = canalId;
    }

}
