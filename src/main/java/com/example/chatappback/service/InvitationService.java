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

    public List<Canal> getCanauxCreesParUser(User user) {
        return invitationRepository.findByExpediteur(user).stream()
                .map(Invitation::getCanal)
                .distinct()
                .toList();
    }

    public List<Invitation> getInvitationsAcceptees(User user) {
        return invitationRepository.findByDestinataireAndAccepteTrue(user);
    }

    public List<Invitation> getInvitationsNonAcceptees(User user) {
        return invitationRepository.findByDestinataireAndAccepteFalse(user);
    }

    public List<Invitation> getInvitationsExpediteur(User user){
        return invitationRepository.findByExpediteur(user);
    }

    public List<User> getDestinatairesDuCanal(Long canalId) {
        List<Invitation> invitations = invitationRepository.findByCanalIdAndAccepteTrue(canalId);
        return invitations.stream()
                .map(Invitation::getDestinataire)
                .collect(Collectors.toList());
    }


}
