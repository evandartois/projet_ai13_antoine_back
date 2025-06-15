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
import java.util.Comparator;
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
            return user.isAdmin() ? "redirect:/admin-dashboard/" : "redirect:/user-dashboard";
        } else {
            model.addAttribute("error", "Identifiants invalides");
            return "login";
        }
    }


    /**
     * Modifier un utilisateur
     * @param id L'identifiant de l'utilisateur à modifier
     * @param confirmPassword Mot de passe de confirmation
     * @param updatedUser Les données mises à jour de l'utilisateur
     * @param avatar Fichier d'avatar (optionnel)
     * @param model Modèle pour la vue
     * @return Redirection vers le tableau de bord admin ou affichage d'une erreur
     */
    @PostMapping("/users/{id}/modifier")
    public String modifierUtilisateur(
            @PathVariable Long id,
            @RequestParam(value = "confirmPassword", required = false) String confirmPassword,
            @ModelAttribute("user") User updatedUser,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar,
            Model model
    ) {
        Optional<User> existingOpt = userService.getUserById(id);
        if (existingOpt.isEmpty()) {
            return "redirect:/admin-dashboard";
        }

        User existing = existingOpt.get();

        // MAJ des champs généraux
        existing.setFirstName(updatedUser.getFirstName());
        existing.setLastName(updatedUser.getLastName());
        existing.setMail(updatedUser.getMail());
        existing.setAdmin(updatedUser.isAdmin());
        existing.setActive(updatedUser.isActive());

        // Modification du mot de passe uniquement si fourni
        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isBlank()) {
            if (confirmPassword == null || !updatedUser.getPassword().equals(confirmPassword)) {
                model.addAttribute("user", existing);
                model.addAttribute("error", "Les mots de passe ne correspondent pas.");
                return "modifier-user";
            }
            existing.setPassword(updatedUser.getPassword());
        }


        // Gestion de l’avatar
        if (avatar != null && !avatar.isEmpty()) {
            try {
                String fileName = UUID.randomUUID() + "_" + avatar.getOriginalFilename();
                Path uploadDir = Paths.get("uploads");
                if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);

                Files.copy(avatar.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);
                existing.setAvatarUrl("/uploads/" + fileName);
            } catch (IOException e) {
                return "redirect:/admin-dashboard?error=upload_failed";
            }
        }

        userService.ajouterUser(existing); // MAJ utilisateur
        return "redirect:/admin-dashboard";
    }

    /**
     * Afficher le tableau de bord admin avec la liste des utilisateurs
     *
     * @param search  Critère de recherche (optionnel)
     * @param sort    Champ de tri (par défaut : "lastName")
     * @param page    Numéro de page (par défaut : 1)
     * @param connectedUser Utilisateur connecté
     * @param order   Ordre de tri (asc ou desc, par défaut : asc)
     * @param model   Modèle pour la vue
     * @return Nom du template Thymeleaf à afficher
     */
    @GetMapping
    public String afficherDashboard(
            @RequestParam(value = "search", required = false) String search,
            @RequestParam(value = "sort", required = false, defaultValue = "lastName") String sort,
            @RequestParam(value = "page", defaultValue = "1") int page,
            @SessionAttribute("user") User connectedUser,
            @RequestParam(value = "order", required = false, defaultValue = "asc") String order,
            Model model
    ) {
        int usersPerPage = 5;
        List<User> allUsers = userService.getAllUsers();

        // Filtrage
        List<User> filteredUsers = allUsers.stream()
                .filter(u -> search == null || search.isBlank()
                        || u.getFirstName().toLowerCase().contains(search.toLowerCase())
                        || u.getLastName().toLowerCase().contains(search.toLowerCase())
                        || u.getMail().toLowerCase().contains(search.toLowerCase()))
                .toList();

        //  Tri strict sur un seul champ
        Comparator<User> comparator = switch (sort) {
            case "firstName" -> Comparator.comparing(User::getFirstName, String.CASE_INSENSITIVE_ORDER);
            case "lastName" -> Comparator.comparing(User::getLastName, String.CASE_INSENSITIVE_ORDER)
                    .thenComparing(User::getFirstName, String.CASE_INSENSITIVE_ORDER);
            default -> null;
        };

        if (comparator != null) {
            if ("desc".equalsIgnoreCase(order)) {
                comparator = comparator.reversed();
            }
            filteredUsers = filteredUsers.stream().sorted(comparator).toList();
        }

        //  Pagination
        int totalPages = (int) Math.ceil((double) filteredUsers.size() / usersPerPage);
        int start = (page - 1) * usersPerPage;
        int end = Math.min(start + usersPerPage, filteredUsers.size());
        List<User> paginatedUsers = filteredUsers.subList(start, end);

        //  Données à injecter dans la vue
        model.addAttribute("users", paginatedUsers);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("search", search);
        model.addAttribute("sort", sort);
        model.addAttribute("order", order);
        model.addAttribute("connectedUser", connectedUser);

        return "admin-dashboard";
    }

    /*
        * Désactiver un utilisateur
        * @param id L'identifiant de l'utilisateur à désactiver
        * @return Redirection vers le tableau de bord admin
        * @return String
        * Redirection vers le tableau de bord admin
     */
    @PostMapping("/users/{id}/desactiver")
    public String desactiverUser(@PathVariable Long id, Model model) {
        boolean success = userService.desactiverUser(id) != null;

        if (!success) {
            model.addAttribute("error", "Impossible de désactiver ce compte.");
        }

        return "redirect:/admin-dashboard";
    }

    /**
     * Activer un utilisateur
     *
     * @param id Identifiant de l'utilisateur à activer
     * @return Redirection vers le tableau de bord admin
     */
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
            @RequestParam(value = "avatar", required = false) MultipartFile avatar,
            Model model){
        // Vérification si l'email existe déjà
               if(checkMailExists(user.getMail())){
            model.addAttribute("error", "Un utilisateur avec cet email existe déjà");
            return "ajouter-user";
        }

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


    /**
     * Afficher les utilisateurs désactivés
     *
     * @param search Critère de recherche (optionnel)
     * @param model  Modèle pour la vue
     * @return Nom du template Thymeleaf à afficher
     */
    @GetMapping("/desactives")
    public String afficherUtilisateursDesactives(
            @RequestParam(value = "search", required = false) String search,
            Model model
    ) {
        List<User> disabledUsers = userService.getUtilisateursDesactives();

        // Filtrage par nom complet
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


    /**
     * Réactiver un utilisateur désactivé
     *
     * @param id Identifiant de l'utilisateur à réactiver
     * @return Redirection vers la liste des utilisateurs désactivés
     */
    @PostMapping("/users/{id}/reactiver")
    public String reactiverUtilisateur(@PathVariable Long id) {
        userService.activerUser(id);
        return "redirect:/admin-dashboard/desactives";
    }

    /**
     * Afficher le formulaire de modification d'un utilisateur
     *
     * @param id    Identifiant de l'utilisateur à modifier
     * @param model Modèle pour la vue
     * @return Nom du template Thymeleaf à afficher
     */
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

    /**
     * Supprimer un utilisateur
     *
     * @param id Identifiant de l'utilisateur à supprimer
     * @return Redirection vers le tableau de bord admin
     */
    @PostMapping("/users/{id}/supprimer")
    public String supprimerUser(@PathVariable Long id) {
        userService.supprimerUser(id);
        return "redirect:/admin-dashboard";
    }

    // Tester si user existe déjà
    @GetMapping("/check-mail")
    @ResponseBody
    public boolean checkMailExists(@RequestParam("mail") String mail) {
        return userService.mailExists(mail);
    }
}
