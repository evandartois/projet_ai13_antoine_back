package com.example.chatappback.controller;

import com.example.chatappback.model.User;
import com.example.chatappback.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("/")
    public String redirectToLogin() {
        return "redirect:/login";
    }



    @PostMapping("/login")
    public String login(@RequestParam String mail,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {

        Optional<User> userOpt = userRepository.findByMailAndPassword(mail, password);

        if (userOpt.isPresent() && userOpt.get().isActive()) {
            User user = userOpt.get();
            session.setAttribute("user", user);

            if (user.isAdmin()) {
                return "redirect:/admin-dashboard";
            } else {
                // Redirection vers frontend React
                return "redirect:http://localhost:5173/user-dashboard";
            }
        } else {
            redirectAttributes.addFlashAttribute("error", "Identifiants incorrects ou compte désactivé.");
            return "redirect:/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
