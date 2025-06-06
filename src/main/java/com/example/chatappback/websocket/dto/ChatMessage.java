// ChatMessage.java
package com.example.chatappback.websocket.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage {

    private String sender;
    private String content;
    private String canalId;    // ID du salon
    private String timestamp;
    private String type;       // type : CHAT / JOIN / AUDIO
}
