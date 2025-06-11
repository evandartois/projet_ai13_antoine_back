package com.example.chatappback.service;

import com.example.chatappback.model.Canal;
import com.example.chatappback.model.Invitation;
import com.example.chatappback.model.User;
import com.example.chatappback.repository.InvitationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class InvitationService {

    @Autowired
    private InvitationRepository invitationRepository;

    /**
     * Envoie une invitation à un utilisateur pour rejoindre un canal.
     * Si une invitation existe déjà pour ce destinataire et ce canal, elle n'est pas dupliquée.
     *
     * @param expediteur   L'utilisateur qui envoie l'invitation
     * @param destinataire L'utilisateur qui reçoit l'invitation
     * @param canal        Le canal pour lequel l'invitation est envoyée
     * @return L'invitation créée ou existante
     */
    public Invitation envoyerInvitation(User expediteur, User destinataire, Canal canal) {
        Invitation existing = invitationRepository.findByDestinataireAndCanal(destinataire, canal);
        if (existing != null) {
            return existing; // ne pas dupliquer
        }

        Invitation invitation = new Invitation();
        invitation.setDateInvitation(new Date());
        invitation.setExpediteur(expediteur);
        invitation.setDestinataire(destinataire);
        invitation.setCanal(canal);
        invitation.setAccepte(false);
        invitation.setVu(false);

        return invitationRepository.save(invitation);
    }

    /**
     * Envoie une invitation à plusieurs utilisateurs pour rejoindre un canal.
     *
     * @param expediteur   L'utilisateur qui envoie l'invitation
     * @param destinataires Les utilisateurs qui reçoivent l'invitation
     * @param canal        Le canal pour lequel l'invitation est envoyée
     * @return La liste des invitations créées
     */
    public List<Invitation> getInvitationsPourUser(User user) {
        return invitationRepository.findByDestinataire(user);
    }

    public Invitation accepterInvitation(Long invitationId) {
        Optional<Invitation> invitationOpt = invitationRepository.findById(invitationId);
        if (invitationOpt.isPresent()) {
            Invitation invitation = invitationOpt.get();
            invitation.setAccepte(true);
            invitation.setVu(true);
            return invitationRepository.save(invitation);
        }
        throw new RuntimeException("Invitation non trouvée avec l'id " + invitationId);
    }

    /**
     * Refuse une invitation en la marquant comme non acceptée et vue.
     *
     * @param invitationId L'ID de l'invitation à refuser
     * @return L'invitation mise à jour
     */
    public Invitation refuserInvitation(Long invitationId) {
        Optional<Invitation> invitationOpt = invitationRepository.findById(invitationId);
        if (invitationOpt.isPresent()) {
            Invitation invitation = invitationOpt.get();
            invitation.setAccepte(false);
            invitation.setVu(true);
            return invitationRepository.save(invitation);
        }
        throw new RuntimeException("Invitation non trouvée avec l'id " + invitationId);
    }

    public void supprimerInvitation(Long invitationId) {
        invitationRepository.deleteById(invitationId);
    }

    /**
     * Récupère les canaux auxquels un utilisateur a été invité et a acceptés.
     *
     * @param user L'utilisateur pour lequel on récupère les canaux
     * @return La liste des canaux acceptés par l'utilisateur
     */
    public List<Canal> getCanauxAcceptesParUser(User user) {
        List<Invitation> invitations = invitationRepository.findByDestinataireAndAccepteTrue(user);
        return invitations.stream()
                .map(Invitation::getCanal)
                .distinct()
                .collect(Collectors.toList());
    }

    public List<Canal> getCanauxInvitationsParUser(User user) {
        return invitationRepository.findByDestinataire(user)
                .stream()
                .map(Invitation::getCanal)
                .distinct()
                .toList();
    }

    /**
     * Récupère les canaux créés par un utilisateur.
     *
     * @param user L'utilisateur pour lequel on récupère les canaux créés
     * @return La liste des canaux créés par l'utilisateur
     */
    public List<Canal> getCanauxCreesParUser(User user) {
        return invitationRepository.findByExpediteur(user).stream()
                .map(Invitation::getCanal)
                .distinct()
                .toList();
    }

    /**
     * Récupère les invitations acceptées par un utilisateur.
     *
     * @param user L'utilisateur pour lequel on récupère les invitations acceptées
     * @return La liste des invitations acceptées
     */
    public List<Invitation> getInvitationsAcceptees(User user) {
        return invitationRepository.findByDestinataireAndAccepteTrue(user);
    }

    /**
     * Récupère les invitations non acceptées par un utilisateur.
     *
     * @param user L'utilisateur pour lequel on récupère les invitations non acceptées
     * @return La liste des invitations non acceptées
     */

    public List<Invitation> getInvitationsNonAcceptees(User user) {
        return invitationRepository.findByDestinataireAndAccepteFalseAndVuFalse(user);
    }
    /**
     * Récupère les invitations envoyées par un utilisateur.
     *
     * @param user L'utilisateur qui a envoyé les invitations
     * @return La liste des invitations envoyées par l'utilisateur
     */
    public List<Invitation> getInvitationsExpediteur(User user){
        return invitationRepository.findByExpediteur(user);
    }

    /**
     * Récupère les destinataires d'un canal spécifique.
     *
     * @param canalId L'ID du canal pour lequel on récupère les destinataires
     * @return La liste des utilisateurs qui ont accepté l'invitation au canal
     */
    public List<User> getDestinatairesDuCanal(Long canalId) {
        List<Invitation> invitations = invitationRepository.findByCanalIdAndAccepteTrue(canalId);
        return invitations.stream()
                .map(Invitation::getDestinataire)
                .collect(Collectors.toList());
    }



}
