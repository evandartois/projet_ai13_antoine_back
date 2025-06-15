package com.example.chatappback.controller;

import com.example.chatappback.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
public class EmailController {

    private final EmailService emailService;

    public EmailController(EmailService emailService) {
        this.emailService = emailService;
    }


    /**
     * Envoie un email à l'adresse spécifiée avec le sujet et le message donnés.
     *
     * @param to      L'adresse email du destinataire
     * @param subject Le sujet de l'email
     * @param message Le contenu de l'email
     * @return Une réponse indiquant que l'email a été envoyé
     */
    @PostMapping("/send")
    public ResponseEntity<String> sendEmail(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String message) {
        emailService.sendEmail(to, subject, message);
        return ResponseEntity.ok("Email envoyé à " + to);
    }
}
