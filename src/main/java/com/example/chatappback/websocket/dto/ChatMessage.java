// ChatMessage.java
package com.example.chatappback.websocket.dto;

import lombok.*;


@Setter
@Getter
@NoArgsConstructor
@Builder
public class ChatMessage {
    // Getters et setters
    private String sender;
    private String content;
    private String canalId; // ID du salon de chat
    private String timestamp;


    public ChatMessage(String sender, String content, String canalId, String timestamp) {
        this.sender = sender;
        this.content = content;
        this.canalId = canalId;
        this.timestamp = timestamp;
    }
    // Ajoute les getters/setters
}