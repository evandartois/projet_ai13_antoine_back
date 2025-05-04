package com.example.chatappback.service;

import com.example.chatappback.model.User;
import com.example.chatappback.repository.CanalRepository;
import com.example.chatappback.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CanalRepository canalRepository;

    // Ajouter un nouvel utilisateur
    public User ajouterUser(User user) {
        user.setActive(true);
        user.setFirstLogin(true);
        return userRepository.save(user);
    }

    // Supprimer un utilisateur par son ID
    public void supprimerUser(Long id) {
        userRepository.deleteById(id);
    }

    // Désactiver un utilisateur
    public User desactiverUser(Long id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            user.setActive(false);
            return userRepository.save(user);
        }
        return null;
    }

    // Récupérer tous les utilisateurs
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Récupérer les utilisateurs désactivés
    public List<User> getUtilisateursDesactives() {
        return userRepository.findByActiveFalse(); // méthode custom dans UserRepository
    }

    // Récupérer un utilisateur par son ID
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    // Récupérer un utilisateur par son mail
    public Optional<User> getUserByMail(String mail) {
        return userRepository.findByMail(mail); // méthode custom à déclarer dans UserRepository
    }

    // Activer un utilisateur
    public User activerUser(Long id) {
        userRepository.findById(id).ifPresent(user -> {
            user.setActive(true);
            userRepository.save(user);
        });
        return null;
    }

    public void updateUser(User user) {
        User existing = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        existing.setFirstName(user.getFirstName());
        existing.setLastName(user.getLastName());
        existing.setMail(user.getMail());
        existing.setAdmin(user.isAdmin());
        existing.setActive(user.isActive());

        userRepository.save(existing);
    }

    public User authentifier(String mail, String password) {
        return userRepository.findByMailAndPassword(mail, password).orElse(null);
    }
}
