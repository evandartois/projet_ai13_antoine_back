package com.example.chatappbck.controller;

import com.example.chatappbck.model.ApiResponse;
import com.example.chatappbck.model.User;
import com.example.chatappbck.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @PostMapping
    public ResponseEntity<User> ajouterUser(@RequestBody User user) {
        User savedUser = userService.ajouterUser(user);
        return ResponseEntity.ok(savedUser); // ← ça doit retourner le user enregistré
    }

    @PatchMapping("/users/{id}/desactiver")
    public ResponseEntity<User> desactiverUser(@PathVariable Long id) {
        User user = userService.desactiverUser(id);
        return ResponseEntity.ok(user);
    }

    @PatchMapping("/users/{id}/activer")
    public ResponseEntity<User> activerUser(@PathVariable Long id) {
        User user = userService.activerUser(id);
        return ResponseEntity.ok(user);

    }



}