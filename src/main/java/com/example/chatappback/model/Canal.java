package com.example.chatappback.model;

import jakarta.persistence.*;

import java.util.Date;

@Table(name = "canal")
@Entity
public class Canal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private Date dateCreation;
    private Date horaire;
    private int duree; // durée en minutes

    @ManyToOne
    @JoinColumn(name = "admin_canal", nullable = false)
    private User programmateur;

    // --- Constructeurs ---
    public Canal() {}

    public Canal(String titre, String description, Date dateCreation, Date horaire, int duree, User programmateur) {
        this.titre = titre;
        this.description = description;
        this.dateCreation = dateCreation;
        this.horaire = horaire;
        this.duree = duree;
        this.programmateur = programmateur;
    }

    // --- Getters & Setters ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Date getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(Date dateCreation) {
        this.dateCreation = dateCreation;
    }

    public Date getHoraire() {
        return horaire;
    }

    public void setHoraire(Date horaire) {
        this.horaire = horaire;
    }

    public int getDuree() {
        return duree;
    }

    public void setDuree(int duree) {
        this.duree = duree;
    }

    public User getProgrammateur() {
        return programmateur;
    }

    public void setProgrammateur(User programmateur) {
        this.programmateur = programmateur;
    }

    // --- Méthode utilitaire ---
    @Override
    public String toString() {
        return "Canal{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", description='" + description + '\'' +
                ", dateCreation=" + dateCreation +
                ", horaire=" + horaire +
                ", duree=" + duree +
                ", programmateurId=" + (programmateur != null ? programmateur.getId() : null) +
                '}';
    }
}
