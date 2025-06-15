package com.example.chatappback.model;

import at.favre.lib.crypto.bcrypt.BCrypt;
import com.example.chatappback.repository.UserRepository;
import jakarta.persistence.*;
import jakarta.persistence.Entity;
import org.springframework.aot.generate.ValueCodeGenerator;


import java.util.ArrayList;
import java.util.List;


@Table(name = "user_entity")
@Entity
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String lastName;
    private String firstName;
    private String mail;
    private String password;
    private boolean admin;
    private boolean active;
    private boolean firstLogin;
    private String avatarUrl;



    public User() {}

    // --- Constructeurs ---
    public User(String lastName, String firstName, String mail, String password, boolean admin) {
        this.lastName = lastName;
        this.firstName = firstName;
        this.mail = mail;
        this.password = password;
        this.admin = admin;
        this.active = true;
        this.firstLogin = true;
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getMail() { return mail; }
    public void setMail(String mail ) { this.mail = mail; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean admin) { this.admin = admin; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public boolean isFirstLogin() { return firstLogin; }
    public void setFirstLogin(boolean firstLogin) { this.firstLogin = firstLogin; }

    public String getAvatarUrl() {return avatarUrl;}
    public void setAvatarUrl(String avatarUrl) {this.avatarUrl = avatarUrl;}



    // --- Méthodes simulées pour la gestion utilisateur ---

    public void ajouterUser(UserRepository userRepository) {
        userRepository.save(this);
        System.out.println("Utilisateur ajouté : " + this.firstName + " " + this.lastName);
    }

    /*
        * Met à jour les informations de l'utilisateur dans la base de données.
        * @param userRepository Le repository pour accéder aux opérations de la base de données.
     */
    public void supprimerUser(UserRepository userRepository) {
        if (this.id != null) {
            userRepository.delete(this);
            System.out.println("Utilisateur supprimé : " + this.firstName + " " + this.lastName);
        } else {
            System.out.println("Impossible de supprimer un utilisateur sans ID.");
        }
    }

    /*
        * Met à jour les informations de l'utilisateur dans la base de données.
        * @param userRepository Le repository pour accéder aux opérations de la base de données.
     */
    public void desactiverUser(UserRepository userRepository) {
        this.active = false;
        userRepository.save(this);
        System.out.println("Utilisateur désactivé : " + this.firstName + " " + this.lastName);
    }
}
