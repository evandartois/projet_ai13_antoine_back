package com.example.chatappback.rest;

import com.example.chatappback.model.User;
import com.example.chatappback.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api/users")
public class UserRestController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> ajouterUser(@RequestBody User user) {
        User savedUser = userService.ajouterUser(user);
        return ResponseEntity.ok(savedUser);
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
                    user.setAvatarUrl(updatedUser.getAvatarUrl());
                    return ResponseEntity.ok(userService.ajouterUser(user));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/avatar")
    public ResponseEntity<String> updateAvatarUrl(@PathVariable Long id, @RequestBody String avatarUrl) {
        return userService.getUserById(id)
                .map(user -> {
                    user.setAvatarUrl(avatarUrl.replace("\"", ""));
                    userService.ajouterUser(user);
                    return ResponseEntity.ok("Avatar URL mis à jour.");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/upload-avatar")
    public ResponseEntity<String> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        Optional<User> userOpt = userService.getUserById(id);
        if (userOpt.isEmpty()) return ResponseEntity.notFound().build();

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path uploadDir = Paths.get("uploads");
        if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);
        Files.copy(file.getInputStream(), uploadDir.resolve(fileName), StandardCopyOption.REPLACE_EXISTING);

        User user = userOpt.get();
        user.setAvatarUrl("/uploads/" + fileName);
        userService.ajouterUser(user);

        return ResponseEntity.ok("Avatar uploadé avec succès");
    }

    @GetMapping("/{id}/avatar")
    public ResponseEntity<String> getAvatarUrl(@PathVariable Long id) {
        return userService.getUserById(id)
                .map(user -> {
                    String avatarUrl = user.getAvatarUrl();
                    if (avatarUrl != null && !avatarUrl.isEmpty()) {
                        return ResponseEntity.ok(avatarUrl);
                    } else {
                        return ResponseEntity.ok("/uploads/default-avatar.png"); // Fichier par défaut
                    }
                })
                .orElse(ResponseEntity.notFound().build());
    }

}
