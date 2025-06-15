package com.example.chatappback.controller;

import com.example.chatappback.model.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://172.20.10.4")
public class AuthRestController {


    /**
     * Récupérer l'utilisateur connecté
     *
     * @param session La session HTTP pour récupérer l'utilisateur connecté
     * @return L'utilisateur connecté ou un message d'erreur si non connecté
     */
    @GetMapping("/me")
    public ResponseEntity<?> getConnectedUser(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Non connecté");
        }
    }
}
