package com.example.chatappback.repository;

import com.example.chatappback.model.Canal;
import com.example.chatappback.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Recherche par mail
    Optional<User> findByMail(String mail);

    // Recherche des utilisateurs actifs
    List<User> findByActiveTrue();

    // Recherche des utilisateurs désactivés
    List<User> findByActiveFalse();

    Optional<User> findByMailAndPassword(String mail, String password);

    boolean existsUserByMail(String mail);
}



