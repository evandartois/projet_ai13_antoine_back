package com.example.chatappback.controller;

import com.example.chatappback.model.User;
import com.example.chatappback.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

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

    @GetMapping
    public String afficherDashboard(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @SessionAttribute("user") User connectedUser,
            Model model

    ) {
        int usersPerPage = 5;
        List<User> allUsers = userService.getAllUsers();

        List<User> filteredUsers = allUsers.stream()
                .filter(u -> search == null || search.isBlank()
                        || u.getFirstName().toLowerCase().contains(search.toLowerCase())
                        || u.getLastName().toLowerCase().contains(search.toLowerCase())
                        || u.getMail().toLowerCase().contains(search.toLowerCase()))
                .toList();

        int totalPages = (int) Math.ceil((double) filteredUsers.size() / usersPerPage);
        int start = (page - 1) * usersPerPage;
        int end = Math.min(start + usersPerPage, filteredUsers.size());
        List<User> paginatedUsers = filteredUsers.subList(start, end);

        model.addAttribute("users", paginatedUsers);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("search", search);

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
    public String ajouterUser(@ModelAttribute("user") User user) {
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

    @PostMapping("/users/{id}/modifier")
    public String modifierUser(@PathVariable Long id, @ModelAttribute("user") User userModifie) {
        userModifie.setId(id); // important si l'ID n'est pas transmis depuis le formulaire
        userService.updateUser(userModifie);
        return "redirect:/admin-dashboard";
    }
}
