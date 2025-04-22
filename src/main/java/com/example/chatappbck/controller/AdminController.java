package com.example.chatappbck.controller;

import com.example.chatappbck.model.ApiResponse;
import com.example.chatappbck.model.User;
import com.example.chatappbck.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public ApiResponse home(Model model) {
        ApiResponse response = new ApiResponse();
        response.setMessage("Welcome to the Chat App Bck");
        response.setSuccess(true);
        return response;
    }




    @GetMapping("/admin")
    public ApiResponse admin(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        ApiResponse response = new ApiResponse();
        response.setMessage("Liste des utilisateurs");
        response.setSuccess(true);
        return response;
    }

    @GetMapping("admin/nouveau-utilisateur")
    public ApiResponse nouveauUtilisateurForm(Model model) {
        model.addAttribute("user", new User());
        ApiResponse response = new ApiResponse();
        response.setMessage("Formulaire pour ajouter un nouvel utilisateur");
        response.setSuccess(true);
        return response;
    }

    @PostMapping("admin/nouveau-utilisateur")
    public String enregistrerNouvelUtilisateur(@ModelAttribute User user) {
        userService.ajouterUser(user);
        ApiResponse response = new ApiResponse();
        response.setMessage("Utilisateur ajouté avec succès");
        response.setSuccess(true);
        return "redirect:/admin";
    }

    @GetMapping("/admin/utilisateurs-desactives")
    public ApiResponse utilisateursDesactives(Model model) {
        List<User> desactives = userService.getUtilisateursDesactives();
        model.addAttribute("users", desactives);
        ApiResponse response = new ApiResponse();
        response.setMessage("Liste des utilisateurs désactivés");
        response.setSuccess(true);
        return response;
    }

    @PostMapping("/admin/utilisateurs-desactives/activer")
    public String activerUtilisateur(@ModelAttribute User user) {
        userService.activerUser(user.getId());
        ApiResponse response = new ApiResponse();
        response.setMessage("Utilisateur activé avec succès");
        response.setSuccess(true);
        return "redirect:/admin/utilisateurs-desactives";
    }
}