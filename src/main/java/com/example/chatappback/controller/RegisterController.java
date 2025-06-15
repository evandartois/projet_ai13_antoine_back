package com.example.chatappback.controller;

import com.example.chatappback.model.User;
import com.example.chatappback.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Controller
public class RegisterController {

    @Autowired
    private UserService userService;

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    /**
     * Enregistrer un nouvel utilisateur
     *
     * @param user              L'utilisateur à enregistrer
     * @param confirmPassword   Le mot de passe de confirmation
     * @param avatar            Le fichier d'avatar de l'utilisateur
     * @param model             Le modèle pour ajouter des attributs à la vue
     * @return Redirection vers la page de connexion ou affichage d'une erreur
     */
    @PostMapping("/register")
    public String registerUser(@ModelAttribute("user") User user,
                               @RequestParam("confirmPassword") String confirmPassword,
                               @RequestParam("avatar") MultipartFile avatar,
                               Model model) {
        // checker si user exite deja par son mail
        if(checkMailExists(user.getMail())){
            model.addAttribute("error", "Un utilisateur avec cet email existe déjà");
            return "register";
        }

        // Vérification des mots de passe
        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Les mots de passe ne correspondent pas");
            return "register";
        }

        // Gestion de l'upload de fichier
        if (!avatar.isEmpty()) {
            try {
                String uploadsDir = "uploads/";
                File uploadDirFile = new File(uploadsDir);
                if (!uploadDirFile.exists()) {
                    uploadDirFile.mkdirs();// création d'un dossier pour image
                }

                String filename = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
                Path filepath = Paths.get(uploadsDir, filename);
                Files.copy(avatar.getInputStream(), filepath, StandardCopyOption.REPLACE_EXISTING);

                user.setAvatarUrl("/uploads/" + filename);
            } catch (IOException e) {
                model.addAttribute("error", "Erreur lors de l’envoi de l’image");
                return "register";
            }
        } else {
            user.setAvatarUrl("https://i.pravatar.cc/100?u=" + user.getMail()); // image par défaut
        }

        userService.register(user);
        return "redirect:/login";
    }

    // Tester si user existe déjà
    @GetMapping("/check-mail")
    @ResponseBody
    public boolean checkMailExists(@RequestParam("mail") String mail) {
        return userService.mailExists(mail);
    }
}
