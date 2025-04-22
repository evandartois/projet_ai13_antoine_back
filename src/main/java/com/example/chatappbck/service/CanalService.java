package com.example.chatappbck.service;

import com.example.chatappbck.model.Canal;
import com.example.chatappbck.model.Invitation;
import com.example.chatappbck.model.User;
import com.example.chatappbck.repository.CanalRepository;
import com.example.chatappbck.repository.InvitationRepository;
import com.example.chatappbck.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class CanalService {

    @Autowired
    private CanalRepository canalRepository;

    public List<Canal> getAllCanaux() {
        return canalRepository.findAll();
    }

    public Optional<Canal> getCanalById(Long id) {
        return canalRepository.findById(id);
    }


    public Canal createCanal(Canal canal) {
        return canalRepository.save(canal);
    }

    public void deleteCanal(Long id) {
        canalRepository.deleteById(id);
    }

    @Autowired
    private InvitationRepository invitationRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Canal> getCanauxByUser(Long userId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return Collections.emptyList();

        List<Invitation> invitations = invitationRepository.findByDestinataire(userOpt.get());
        return invitations.stream()
                .map(Invitation::getCanal)
                .distinct()
                .toList();
    }



}
