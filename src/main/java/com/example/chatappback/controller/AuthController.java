package com.example.chatappback.controller;

import at.favre.lib.crypto.bcrypt.BCrypt;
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

    /**
     * Authentification de l'utilisateur
     *
     * @param mail              L'email de l'utilisateur
     * @param password          Le mot de passe de l'utilisateur
     * @param session           La session HTTP pour stocker l'utilisateur connecté
     * @param redirectAttributes Pour ajouter des messages flash
     * @return Redirection vers le tableau de bord utilisateur ou administrateur
     */
    @PostMapping("/login")
    public String login(@RequestParam String mail,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {

        Optional<User> userOpt = userRepository.findByMail(mail);

        if (userOpt.isEmpty() || !userOpt.get().isActive()) {
            redirectAttributes.addFlashAttribute("error", "Identifiants incorrects ou compte désactivé.");
            return "redirect:/login";
        }

        System.out.println(password);

        BCrypt.Result result = BCrypt.verifyer().verify(password.toCharArray(), userOpt.get().getPassword());
        System.out.println(result.verified);

        if (result.verified) {
            User user = userOpt.get();
            session.setAttribute("user", user);

            if (user.isAdmin()) {
                return "redirect:/admin-dashboard";
            } else {
                // Redirection vers frontend React
                return "redirect:http://172.20.10.4:5173/user-dashboard";
            }
        } else {
            redirectAttributes.addFlashAttribute("error", "Identifiants incorrects ou compte désactivé.");
            return "redirect:/login";
        }
    }

    // Fonction pour déconnecter l'utilisateur
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }

}
