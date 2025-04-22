-- =============================
--  SUPPRESSION DES TABLES
-- =============================

DROP TABLE IF EXISTS invitation CASCADE;
DROP TABLE IF EXISTS canal CASCADE;
DROP TABLE IF EXISTS user_entity CASCADE;

-- =============================
--  TABLE DES UTILISATEURS
-- =============================

CREATE TABLE user_entity (
                             id SERIAL PRIMARY KEY,
                             first_name VARCHAR(100),
                             last_name VARCHAR(100),
                             mail VARCHAR(150) NOT NULL UNIQUE,
                             password VARCHAR(255) NOT NULL,
                             admin BOOLEAN DEFAULT FALSE,
                             active BOOLEAN DEFAULT TRUE,
                             first_login BOOLEAN DEFAULT TRUE
);

-- =============================
--  TABLE DES CANAUX
-- =============================

CREATE TABLE canal (
                       id SERIAL PRIMARY KEY,
                       titre VARCHAR(100) NOT NULL,
                       description TEXT,
                       date_creation TIMESTAMP,
                       horaire TIMESTAMP,
                       duree INT
);

-- =============================
--  TABLE DES INVITATIONS
-- =============================

CREATE TABLE invitation (
                            id SERIAL PRIMARY KEY,
                            date_invitation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            accepte BOOLEAN DEFAULT FALSE,
                            vu BOOLEAN DEFAULT FALSE,
                            user_id BIGINT,
                            canal_id BIGINT,
                            expediteur_id BIGINT,
                            destinataire_id BIGINT,
                            FOREIGN KEY (expediteur_id) REFERENCES user_entity(id) ON DELETE SET NULL,
                            FOREIGN KEY (destinataire_id) REFERENCES user_entity(id) ON DELETE CASCADE,
                            FOREIGN KEY (canal_id) REFERENCES canal(id) ON DELETE CASCADE
);

-- DONNÉES DE TEST : USERS
INSERT INTO user_entity (id, first_name, last_name, mail, password, admin, active, first_login)
VALUES
    (1, 'Prenom1', 'Nom1', 'user1@mail.com', 'pwd1', FALSE, TRUE, TRUE),
    (2, 'Prenom2', 'Nom2', 'user2@mail.com', 'pwd2', TRUE, TRUE, TRUE),
    (3, 'Prenom3', 'Nom3', 'user3@mail.com', 'pwd3', FALSE, FALSE, TRUE),
    (4, 'Prenom4', 'Nom4', 'user4@mail.com', 'pwd4', TRUE, TRUE, TRUE),
    (5, 'Prenom5', 'Nom5', 'user5@mail.com', 'pwd5', FALSE, TRUE, TRUE),
    (6, 'Prenom6', 'Nom6', 'user6@mail.com', 'pwd6', TRUE, FALSE, TRUE),
    (7, 'Prenom7', 'Nom7', 'user7@mail.com', 'pwd7', FALSE, TRUE, TRUE),
    (8, 'Prenom8', 'Nom8', 'user8@mail.com', 'pwd8', TRUE, TRUE, TRUE),
    (9, 'Prenom9', 'Nom9', 'user9@mail.com', 'pwd9', FALSE, FALSE, TRUE),
    (10, 'Prenom10', 'Nom10', 'user10@mail.com', 'pwd10', TRUE, TRUE, TRUE);

-- DONNÉES DE TEST : CANAUX
INSERT INTO canal (id, titre, description, date_creation, horaire, duree)
VALUES
    (1, 'Canal 1', 'Description du canal 1', '2025-04-21 10:00:00', '2025-04-21 10:00:00', 65),
    (2, 'Canal 2', 'Description du canal 2', '2025-04-22 10:00:00', '2025-04-22 10:00:00', 70),
    (3, 'Canal 3', 'Description du canal 3', '2025-04-23 10:00:00', '2025-04-23 10:00:00', 75),
    (4, 'Canal 4', 'Description du canal 4', '2025-04-24 10:00:00', '2025-04-24 10:00:00', 80),
    (5, 'Canal 5', 'Description du canal 5', '2025-04-25 10:00:00', '2025-04-25 10:00:00', 85),
    (6, 'Canal 6', 'Description du canal 6', '2025-04-26 10:00:00', '2025-04-26 10:00:00', 90),
    (7, 'Canal 7', 'Description du canal 7', '2025-04-27 10:00:00', '2025-04-27 10:00:00', 95),
    (8, 'Canal 8', 'Description du canal 8', '2025-04-28 10:00:00', '2025-04-28 10:00:00', 100),
    (9, 'Canal 9', 'Description du canal 9', '2025-04-29 10:00:00', '2025-04-29 10:00:00', 105),
    (10, 'Canal 10', 'Description du canal 10', '2025-04-30 10:00:00', '2025-04-30 10:00:00', 110);

-- DONNÉES DE TEST : INVITATIONS
INSERT INTO invitation (id, date_invitation, accepte, vu, user_id, canal_id, expediteur_id, destinataire_id)
VALUES
    (1, '2025-04-20 11:00:00', FALSE, TRUE, 2, 1, 4, 2),
    (2, '2025-04-20 12:00:00', TRUE, TRUE, 4, 2, 9, 4),
    (3, '2025-04-20 13:00:00', FALSE, FALSE, 7, 3, 6, 7),
    (4, '2025-04-20 14:00:00', TRUE, TRUE, 8, 4, 6, 8),
    (5, '2025-04-20 15:00:00', FALSE, TRUE, 5, 5, 10, 5),
    (6, '2025-04-20 16:00:00', TRUE, FALSE, 10, 6, 5, 10),
    (7, '2025-04-20 17:00:00', FALSE, TRUE, 7, 7, 1, 7),
    (8, '2025-04-20 18:00:00', TRUE, TRUE, 1, 8, 5, 1),
    (9, '2025-04-20 19:00:00', FALSE, FALSE, 5, 9, 1, 5),
    (10, '2025-04-20 20:00:00', TRUE, TRUE, 9, 10, 6, 9);

