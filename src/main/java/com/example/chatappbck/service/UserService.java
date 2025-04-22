package com.example.chatappbck.service;

import com.example.chatappbck.model.Canal;
import com.example.chatappbck.model.User;
import com.example.chatappbck.repository.CanalRepository;
import com.example.chatappbck.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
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
    public void activerUser(Long id) {
        userRepository.findById(id).ifPresent(user -> {
            user.setActive(true);
            userRepository.save(user);
        });
    }


}
