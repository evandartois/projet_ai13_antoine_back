package com.example.chatappbck.rest;

import com.example.chatappbck.model.Canal;
import com.example.chatappbck.model.User;
import com.example.chatappbck.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/users")
public class UserRestController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> ajouterUser(@RequestBody User user) {
        User savedUser = userService.ajouterUser(user);
        return ResponseEntity.ok(savedUser); // ← ça doit retourner le user enregistré
    }

    @PatchMapping("/{id}/activer")
    public ResponseEntity<User> activerUser(@PathVariable Long id) {
        userService.activerUser(id);
        return ResponseEntity.ok().build();
    }



    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerUser(@PathVariable Long id) {
        userService.supprimerUser(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/desactiver")
    public ResponseEntity<User> desactiverUser(@PathVariable Long id) {
        User user = userService.desactiverUser(id);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/desactives")
    public ResponseEntity<List<User>> getUtilisateursDesactives() {
        return ResponseEntity.ok(userService.getUtilisateursDesactives());
    }

    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User updatedUser) {
        return userService.getUserById(id)
                .map(user -> {
                    user.setLastName(updatedUser.getLastName());
                    user.setFirstName(updatedUser.getFirstName());
                    user.setMail(updatedUser.getMail());
                    user.setAdmin(updatedUser.isAdmin());
                    user.setActive(updatedUser.isActive());
                    // ajoute d'autres setters si nécessaire
                    return ResponseEntity.ok(userService.ajouterUser(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }



}
