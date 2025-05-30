// WebSocketConfig.java
package com.example.chatappback.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;

@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    /* * Configuration de WebSocket pour le chat en temps réel
     * - Active le message broker simple
     * - Définit les préfixes pour les destinations d'application et de message
     * - Configure les points de terminaison STOMP
     * - Configure la taille des messages et les limites de tampon
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic"); // pour le broadcast
        config.setApplicationDestinationPrefixes("/app"); // pour les messages envoyés
    }

    /* * Configuration des points de terminaison WebSocket
     * - Définit le point d'entrée pour les connexions WebSocket
     * - Autorise toutes les origines pour les requêtes SockJS
     */
    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws") // Le point d’entrée SockJS
                .setAllowedOriginPatterns("*") // Autoriser toutes les origines (adresses IP)
                .withSockJS();
    }

    /* * Configuration des paramètres de transport WebSocket
     * - Définit la taille maximale des messages, la taille du tampon d'envoi et le délai d'envoi
     */
    @Override
    public void configureWebSocketTransport(WebSocketTransportRegistration registration) {
        registration.setMessageSizeLimit(200 * 1024); // 200 KB
        registration.setSendBufferSizeLimit(512 * 1024);
        registration.setSendTimeLimit(20000);
    }


}
