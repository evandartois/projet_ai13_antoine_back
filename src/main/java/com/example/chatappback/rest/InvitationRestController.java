package com.example.chatappback.rest;

import com.example.chatappback.model.Canal;
import com.example.chatappback.model.Invitation;
import com.example.chatappback.model.User;
import com.example.chatappback.repository.InvitationRepository;
import com.example.chatappback.service.CanalService;
import com.example.chatappback.service.InvitationService;
import com.example.chatappback.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/invitations")
@CrossOrigin(origins = "http://172.20.10.4:5173")
public class InvitationRestController {

    @Autowired private InvitationService invitationService;
    @Autowired private UserService userService;
    @Autowired private CanalService canalService;
    @Autowired private InvitationRepository invitationRepository;

    // Fonction pour envoyer une invitation lié à un canal à un user
    @PostMapping
    public ResponseEntity<Invitation> envoyerInvitation(@RequestParam Long expediteurId,
                                                        @RequestParam Long destinataireId,
                                                        @RequestParam Long canalId) {
        User expediteur = userService.getUserById(expediteurId).orElseThrow();
        User destinataire = userService.getUserById(destinataireId).orElseThrow();
        Canal canal = canalService.getCanalById(canalId).orElseThrow();

        Invitation invitation = invitationService.envoyerInvitation(expediteur, destinataire, canal);
        return ResponseEntity.ok(invitation);
    }

    // Liste des invitations dans lesquelles un user est participant
    @GetMapping("/destinataire/{userId}")
    public ResponseEntity<List<Invitation>> getInvitationsPourUser(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        return ResponseEntity.ok(invitationService.getInvitationsPourUser(user));
    }

    // Liste des users participants d'un canal donné
    @GetMapping("/{canalId}/destinataires")
    public ResponseEntity<List<User>> getDestinatairesByCanal(@PathVariable Long canalId) {
        List<User> participants = invitationService.getDestinatairesDuCanal(canalId);
        return ResponseEntity.ok(participants);
    }


    // Liste des invitations emis par un user
    @GetMapping("/expediteur/{userId}")
    public ResponseEntity<List<Invitation>> getInvitationsExpediteur(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        List<Invitation> invitations = invitationRepository.findByExpediteur(user);
        return ResponseEntity.ok(invitations);
    }

    @GetMapping("/accepted/{userId}")
    public ResponseEntity<List<Invitation>> getInvitationsAcceptees(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        List<Invitation> invites = invitationService.getInvitationsAcceptees(user);
        return ResponseEntity.ok(invites);
    }

    @GetMapping("/accepted-canaux/{userId}")
    public ResponseEntity<List<Canal>> getCanauxAcceptes(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        List<Canal> canaux = invitationService.getCanauxAcceptesParUser(user);
        return ResponseEntity.ok(canaux);
    }

    // Ici ce sont les invitations en attente
    @GetMapping("/pending/{userId}")
    public ResponseEntity<List<Invitation>> getInvitationsNonAcceptees(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        List<Invitation> nonAcceptees = invitationService.getInvitationsNonAcceptees(user);
        return ResponseEntity.ok(nonAcceptees);
    }

    // Fonction permettant d'accepter les invitations
    @PatchMapping("/{id}/accepter")
    public ResponseEntity<Invitation> accepter(@PathVariable Long id) {
        Invitation invitation = invitationService.accepterInvitation(id);
        return ResponseEntity.ok(invitation);
    }

    // Fonction permettant de mettre à jour l'etat de attribut refuser d'une invitation
    @PatchMapping("/{id}/refuser")
    public ResponseEntity<?> refuserInvitation(@PathVariable Long id) {
        invitationService.refuserInvitation(id);
        return ResponseEntity.ok().build();
    }


    // Fonction pour supprimer une invitation
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(@PathVariable Long id) {
        invitationService.supprimerInvitation(id);
        return ResponseEntity.noContent().build();
    }

    // Liste des canaux dans lesquelles un user est participant
    @GetMapping("/all/{userId}")
    public ResponseEntity<List<Canal>> getAllCanauxPourUser(@PathVariable Long userId) {
        User user = userService.getUserById(userId).orElseThrow();
        List<Canal> canaux = invitationService.getCanauxInvitationsParUser(user);
        return ResponseEntity.ok(canaux);
    }
}
