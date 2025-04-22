package com.example.chatappbck.model;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name="canaux")
public class Canal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String description;
    private Date dateCreation;
    private Date horaire;
    private int duree; // durée en minutes par exemple

    // --- Constructeurs ---
    public Canal() {}

    public Canal(String titre, String description, Date dateCreation, Date horaire, int duree) {
        this.titre = titre;
        this.description = description;
        this.dateCreation = dateCreation;
        this.horaire = horaire;
        this.duree = duree;
    }

    // --- Getters & Setters ---

    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }

    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }

    public void setDescription(String description) { this.description = description; }

    public Date getDateCreation() { return dateCreation; }

    public void setDateCreation(Date dateCreation) { this.dateCreation = dateCreation; }

    public Date getHoraire() { return horaire; }

    public void setHoraire(Date horaire) { this.horaire = horaire; }

    public int getDuree() { return duree; }

    public void setDuree(int duree) { this.duree = duree; }

    // --- Méthode utilitaire optionnelle ---
    @Override
    public String toString() {
        return "Canal{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", description='" + description + '\'' +
                ", dateCreation=" + dateCreation +
                ", horaire=" + horaire +
                ", duree=" + duree +
                '}';
    }



}
