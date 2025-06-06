package com.example.chatappback.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/admin-dashboard/send-email")
    public String showSendEmailPage() {
        return "send-email";
    }
}
