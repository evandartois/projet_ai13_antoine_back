package com.example.chatappbck.repository;

import com.example.chatappbck.model.Invitation;
import com.example.chatappbck.model.User;
import com.example.chatappbck.model.Canal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Arrays;
import java.util.List;

public interface InvitationRepository extends JpaRepository<Invitation, Long> {

    // Invitations reçues par un utilisateur
    List<Invitation> findByDestinataire(User destinataire);

    // Invitations envoyées par un utilisateur
    List<Invitation> findByExpediteur(User expediteur);

    // Invitations liées à un canal
    List<Invitation> findByCanal(Canal canal);

    // Invitation unique pour un user + canal
    Invitation findByDestinataireAndCanal(User destinataire, Canal canal);

    List<Invitation> findByCanalIdAndAccepteTrue(Long canalId);


    List<Invitation> findByDestinataireAndAccepteTrue(User destinataire);


    List<Invitation> findByDestinataireAndAccepteFalse(User user);


}