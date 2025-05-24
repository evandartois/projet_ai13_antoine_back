package com.example.chatappback.service;

import com.example.chatappback.model.Canal;
import com.example.chatappback.model.Invitation;
import com.example.chatappback.model.User;
import com.example.chatappback.repository.CanalRepository;
import com.example.chatappback.repository.InvitationRepository;
import com.example.chatappback.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class CanalService {

    @Autowired
    private CanalRepository canalRepository;

    @Autowired
    private InvitationRepository invitationRepository;

    @Autowired
    private UserRepository userRepository;

    // Récupérer tous les canaux
    public List<Canal> getAllCanaux() {
        return canalRepository.findAll();
    }

    // Récupérer un canal par son id
    public Optional<Canal> getCanalById(Long id) {
        return canalRepository.findById(id);
    }

    // Créer un canal
    public Canal createCanal(Canal canal) {
        return canalRepository.save(canal);
    }

    // Supprimer un canal
    public void deleteCanal(Long id) {
        canalRepository.deleteById(id);
    }

    // Récupérer les canaux où l'utilisateur est destinataire via une invitation
    public List<Canal> getCanauxByUser(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return Collections.emptyList();

        // Récupérer les invitations de l'utilisateur par son id
        List<Invitation> invitations = invitationRepository.findByDestinataire(userOpt.get());
        return invitations.stream()
                .map(Invitation::getCanal)
                .distinct()
                .toList();
    }

    // Récupérer les canaux programmés (créés) par un utilisateur
    public List<Canal> getCanauxProgrammesPar(User user) {
        return canalRepository.findByProgrammateur(user);
    }
}
