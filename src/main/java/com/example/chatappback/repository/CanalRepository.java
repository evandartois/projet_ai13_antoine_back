package com.example.chatappback.repository;

import com.example.chatappback.model.Canal;
import com.example.chatappback.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CanalRepository extends JpaRepository<Canal, Long> {
    // Tu peux ajouter ici des méthodes comme :
    List<Canal> findAllByTitreContainingIgnoreCase(String keyword);

    // Liste des canaux créés par un programmateur
    List<Canal> findByProgrammateur(User user);

}
