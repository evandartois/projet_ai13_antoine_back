package com.example.chatappback.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {


    // Affichze la page d'envoi d'email pour l'administrateur
    @GetMapping("/admin-dashboard/send-email")
    public String showSendEmailPage() {
        return "send-email";
    }
}
