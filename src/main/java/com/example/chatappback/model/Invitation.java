package com.example.chatappback.model;

import jakarta.persistence.*;
import java.util.Date;

@Table(name="invitation")
@Entity
public class Invitation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private boolean accepte;
    private boolean vu;
    private Date dateInvitation;

    // --- Relations ---
    @ManyToOne
    @JoinColumn(name = "canal_id")
    private Canal canal;

    @ManyToOne
    @JoinColumn(name = "expediteur_id")
    private User expediteur;

    @ManyToOne
    @JoinColumn(name = "destinataire_id")
    private User destinataire;

    // --- Constructeurs ---
    public Invitation() {}

    public Invitation(User expediteur, User destinataire, Canal canal) {
        this.dateInvitation = new Date();
        this.accepte = false;
        this.vu = false;
        this.expediteur = expediteur;
        this.destinataire = destinataire;
        this.canal = canal;
    }

    // --- Getters & Setters ---
    public Long getId() { return id; }

    public void setId(Long id) { this.id = id; }

    public Date getDateInvitation() { return dateInvitation; }

    public void setDateInvitation(Date dateInvitation) { this.dateInvitation = dateInvitation; }

    public boolean isAccepte() { return accepte; }

    public void setAccepte(boolean accepte) { this.accepte = accepte; }

    public boolean isVu() { return vu; }

    public void setVu(boolean vu) { this.vu = vu; }

    public User getExpediteur() { return expediteur; }

    public void setExpediteur(User expediteur) { this.expediteur = expediteur; }

    public User getDestinataire() { return destinataire; }

    public void setDestinataire(User destinataire) { this.destinataire = destinataire; }

    public Canal getCanal() { return canal; }

    public void setCanal(Canal canal) { this.canal = canal; }

    // --- Méthode métier ---
    public void inviter() {
        if (this.vu && this.accepte) {
            System.out.println("L'utilisateur a déjà accepté l'invitation au canal.");
        } else if (this.vu && !this.accepte) {
            System.out.println("L'invitation est déjà en attente de réponse.");
        } else {
            this.dateInvitation = new Date();
            this.accepte = false;
            this.vu = false;

            System.out.println("Invitation envoyée à " +
                    destinataire.getFirstName() + " pour le canal '" + canal.getTitre() + "'");
        }
    }
}
