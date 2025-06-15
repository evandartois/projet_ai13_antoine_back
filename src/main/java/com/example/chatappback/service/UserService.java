package com.example.chatappback.service;

import at.favre.lib.crypto.bcrypt.BCrypt;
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

    /*
        * Ajouter ou mettre à jour un utilisateur.
        * Si l'utilisateur n'a pas d'ID, il s'agit d'une création.
        * Si l'utilisateur a un ID, il s'agit d'une mise à jour.
        * La méthode gère également le mot de passe :
        * - Si un mot de passe est fourni, il est haché avec BCrypt.
     */
    public User ajouterUser(User user) {
        // Si c'est une création
        if (user.getId() == null) {
            user.setActive(true);
            user.setFirstLogin(true);
        }

        // Gestion du mot de passe
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            String bcryptHashString = BCrypt.withDefaults().hashToString(12, user.getPassword().toCharArray());
            user.setPassword(bcryptHashString);
        } else if (user.getId() != null) {
            // En mise à jour, on garde l'ancien mot de passe
            userRepository.findById(user.getId()).ifPresent(existing -> {
                user.setPassword(existing.getPassword());
            });
        }

        return userRepository.save(user);
    }


    // Supprimer un utilisateur par son ID
    public void supprimerUser(Long id) {
        userRepository.deleteById(id);
    }

    /*
        Désactiver un utilisateur par son ID.
        Met à jour l'état de l'utilisateur pour le marquer comme inactif.
        Retourne l'utilisateur désactivé ou null si l'utilisateur n'existe pas.
     */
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

    /*
        Met à jour les informations d'un utilisateur.
        Vérifie d'abord si l'utilisateur existe, puis met à jour ses informations.
        Si l'utilisateur n'existe pas, une exception est levée.
     */
    public void updateUser(User user) {
        User existing = userRepository.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        existing.setFirstName(user.getFirstName());
        existing.setLastName(user.getLastName());
        existing.setMail(user.getMail());
        existing.setAdmin(user.isAdmin());
        existing.setActive(user.isActive());
        existing.setAvatarUrl(user.getAvatarUrl());

        userRepository.save(existing);
    }


    public User authentifier(String mail, String password) {
        return userRepository.findByMail(mail).orElse(null);
    }

    public User register(User user) {
        String hashed = BCrypt.withDefaults().hashToString(12, user.getPassword().toCharArray());
        if (mailExists(user.getMail())) {
            throw new RuntimeException("L'adresse e-mail est déjà utilisée.");
        }

        user.setActive(true);
        user.setPassword(hashed);
        return userRepository.save(user);
    }

    public boolean mailExists(String mail) {
        return userRepository.existsUserByMail(mail);
    }
}
