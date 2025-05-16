package com.example.chatappback.controller;

import com.example.chatappback.model.User;
import com.example.chatappback.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Controller
@SessionAttributes("connectedUser")
@RequestMapping("/admin-dashboard")
public class AdminController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public String login(@RequestParam String mail,
            @RequestParam String password,
            Model model
    ) {
        User user = userService.authentifier(mail, password);
        if (user != null) {
            return user.isAdmin() ? "redirect:/admin-dashboard" : "redirect:/user-dashboard";
        } else {
            model.addAttribute("error", "Identifiants invalides");
            return "login";
        }
    }

    @PostMapping("/users/{id}/modifier")
    public String updateUserForm(
            @PathVariable Long id,
            @RequestParam("confirmPassword") String confirmPassword,
            Model model,
            @ModelAttribute("user") User updatedUser,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar) {

        updatedUser.setId(id); // important si l'ID n'est pas transmis depuis le formulaire
        Optional<User> existingOpt = userService.getUserById(id);
        if (existingOpt.isEmpty()) {
            return "redirect:/admin-dashboard";
        }

        User existing = existingOpt.get();
        existing.setFirstName(updatedUser.getFirstName());
        existing.setLastName(updatedUser.getLastName());
        existing.setMail(updatedUser.getMail());
        existing.setAdmin(updatedUser.isAdmin());
        existing.setActive(updatedUser.isActive());

        if (!updatedUser.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Les mots de passe ne correspondent pas");
            return "register";
        }

        //  Upload de fichier depuis disque
        if (avatar != null && !avatar.isEmpty()) {
            try {
                String fileName = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
                Path uploadDir = Paths.get("uploads");
                if (!Files.exists(uploadDir)) {
                    Files.createDirectories(uploadDir);
                    Files.copy(avatar.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                } else {
                    Files.copy(avatar.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                }
                existing.setAvatarUrl("/uploads/" + fileName);
            } catch (IOException e) {
                return "redirect:/admin-dashboard?error=upload_failed";
            }
        } else {
            // Si pas de fichier, on garde l'URL actuelle
            existing.setAvatarUrl(existing.getAvatarUrl());
        }
        userService.ajouterUser(existing);
        return "redirect:/admin-dashboard";
    }

    @GetMapping
    public String afficherDashboard(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "sort", required = false, defaultValue = "lastName") String sort,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @SessionAttribute("user") User connectedUser,
            Model model
    ) {
        int usersPerPage = 5;
        List<User> allUsers = userService.getAllUsers();

        // 🔍 Filtrage
        List<User> filteredUsers = allUsers.stream()
                .filter(u -> search == null || search.isBlank()
                        || u.getFirstName().toLowerCase().contains(search.toLowerCase())
                        || u.getLastName().toLowerCase().contains(search.toLowerCase())
                        || u.getMail().toLowerCase().contains(search.toLowerCase()))
                .toList();

        // ↕ Tri selon le paramètre `sort`
        filteredUsers = switch (sort) {
            case "firstName" -> filteredUsers.stream()
                    .sorted((a, b) -> a.getFirstName().compareToIgnoreCase(b.getFirstName()))
                    .toList();
            default -> filteredUsers.stream()
                    .sorted((a, b) -> a.getLastName().compareToIgnoreCase(b.getLastName()))
                    .toList();
        };

        // Pagination
        int totalPages = (int) Math.ceil((double) filteredUsers.size() / usersPerPage);
        int start = (page - 1) * usersPerPage;
        int end = Math.min(start + usersPerPage, filteredUsers.size());
        List<User> paginatedUsers = filteredUsers.subList(start, end);

        model.addAttribute("users", paginatedUsers);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("connectedUser", connectedUser);

        return "admin-dashboard";
    }

    @PostMapping("/users/{id}/desactiver")
    public String desactiverUser(@PathVariable Long id, Model model) {
        boolean success = userService.desactiverUser(id) != null;

        if (!success) {
            model.addAttribute("error", "Impossible de désactiver ce compte.");
        }

        return "redirect:/admin-dashboard";
    }

    @PostMapping("/users/{id}/activer")
    public String activerUser(@PathVariable Long id) {
        userService.activerUser(id);
        return "redirect:/admin-dashboard";
    }

    @GetMapping("/ajouter")
    public String afficherFormulaireAjout(Model model) {
        User user = new User();
        user.setActive(true);         // comme dans ton React : utilisateur actif par défaut
        user.setFirstLogin(true);     // pour gestion première connexion
        model.addAttribute("user", user);
        return "ajouter-user";
    }


    @PostMapping("/ajouter")
    public String ajouterUser(
            @ModelAttribute("user") User user,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar) {

        if (avatar != null && !avatar.isEmpty()) {
            try {
                String fileName = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
                Path uploadDir = Paths.get("uploads");
                if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);
                Files.copy(avatar.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                user.setAvatarUrl("/uploads/" + fileName);
            } catch (IOException e) {
                return "redirect:/admin-dashboard?error=upload";
            }
        }

        userService.ajouterUser(user);
        return "redirect:/admin-dashboard";
    }


    @GetMapping("/desactives")
    public String afficherUtilisateursDesactives(
            @RequestParam(value = "search", required = false) String search,
            Model model
    ) {
        List<User> disabledUsers = userService.getUtilisateursDesactives();

        if (search != null && !search.isBlank()) {
            String query = search.toLowerCase();
            disabledUsers = disabledUsers.stream()
                    .filter(u -> (u.getFirstName() + " " + u.getLastName()).toLowerCase().contains(query))
                    .toList();
        }

        model.addAttribute("users", disabledUsers);
        model.addAttribute("search", search);
        return "utilisateurs-desactives";
    }

    @PostMapping("/users/{id}/reactiver")
    public String reactiverUtilisateur(@PathVariable Long id) {
        userService.activerUser(id);
        return "redirect:/admin-dashboard/desactives";
    }

    @GetMapping("/users/{id}/modifier")
    public String afficherFormulaireModification(@PathVariable Long id, Model model) {
        Optional<User> user = userService.getUserById(id);
        if (user.isPresent()) {
            model.addAttribute("user", user.get());
            return "modifier-user"; // le fichier Thymeleaf s'appelle modifier-user.html
        } else {
            return "redirect:/admin-dashboard";
        }
    }

    @PostMapping("/users/{id}/supprimer")
    public String supprimerUser(@PathVariable Long id) {
        userService.supprimerUser(id);
        return "redirect:/admin-dashboard";
    }


}
