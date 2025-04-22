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
                            canal_id BIGINT,
                            expediteur_id BIGINT,
                            destinataire_id BIGINT,
                            FOREIGN KEY (canal_id) REFERENCES canal(id) ON DELETE CASCADE,
                            FOREIGN KEY (expediteur_id) REFERENCES user_entity(id) ON DELETE SET NULL,
                            FOREIGN KEY (destinataire_id) REFERENCES user_entity(id) ON DELETE CASCADE
);

-- =============================
--  DONNÉES DE TEST : USERS
-- =============================
INSERT INTO user_entity (first_name, last_name, mail, password, admin, active, first_login) VALUES
                                                                                                ('Jean', 'Dupont', 'jean.dupont@mail.com', '1234', FALSE, TRUE, TRUE),
                                                                                                ('Claire', 'Martin', 'claire.martin@mail.com', '1234', TRUE, TRUE, TRUE),
                                                                                                ('Luc', 'Durand', 'luc.durand@mail.com', '1234', FALSE, TRUE, TRUE),
                                                                                                ('Emma', 'Bernard', 'emma.bernard@mail.com', '1234', FALSE, TRUE, TRUE),
                                                                                                ('Léo', 'Lambert', 'leo.lambert@mail.com', '1234', FALSE, FALSE, TRUE),
                                                                                                ('Sophie', 'Moreau', 'sophie.moreau@mail.com', 'azerty', TRUE, TRUE, TRUE),
                                                                                                ('Hugo', 'Roche', 'hugo.roche@mail.com', 'hugo123', FALSE, TRUE, TRUE),
                                                                                                ('Manon', 'Faure', 'manon.faure@mail.com', 'manonpass', FALSE, TRUE, TRUE),
                                                                                                ('Thomas', 'Chevalier', 'thomas.chevalier@mail.com', '123456', TRUE, TRUE, TRUE),
                                                                                                ('Inès', 'Perrot', 'ines.perrot@mail.com', 'ines456', FALSE, TRUE, TRUE);

-- =============================
--  DONNÉES DE TEST : CANAUX
-- =============================
INSERT INTO canal (titre, description, date_creation, horaire, duree) VALUES
                                                                          ('Canal Général', 'Discussion libre pour tous', '2025-04-20 10:00:00', '2025-04-20 10:00:00', 120),
                                                                          ('Projet Backend', 'Coordination des développeurs Spring Boot', '2025-04-21 09:00:00', '2025-04-21 09:00:00', 90),
                                                                          ('UX/UI', 'Retours sur le design', '2025-04-22 14:00:00', '2025-04-22 14:00:00', 60),
                                                                          ('Frontend React', 'Frontend avec Tailwind & React', '2025-04-22 11:00:00', '2025-04-22 11:00:00', 75),
                                                                          ('DevOps', 'CI/CD & Dockerisation', '2025-04-23 13:00:00', '2025-04-23 13:00:00', 100),
                                                                          ('Sprints', 'Planification Agile', '2025-04-24 15:00:00', '2025-04-24 15:00:00', 50),
                                                                          ('Revue de code', 'Commentaires de Pull Requests', '2025-04-25 16:00:00', '2025-04-25 16:00:00', 45),
                                                                          ('Tests', 'Couverture & automatisation', '2025-04-26 09:00:00', '2025-04-26 09:00:00', 60),
                                                                          ('Release', 'Préparation déploiement', '2025-04-27 17:00:00', '2025-04-27 17:00:00', 40),
                                                                          ('Support', 'Réponses aux bugs & tickets', '2025-04-28 10:00:00', '2025-04-28 10:00:00', 30);

-- =============================
--  DONNÉES DE TEST : INVITATIONS
-- =============================
INSERT INTO invitation (date_invitation, accepte, vu, canal_id, expediteur_id, destinataire_id) VALUES
                                                                                                    ('2025-04-20 11:00:00', FALSE, FALSE, 1, 1, 3),
                                                                                                    ('2025-04-21 10:00:00', TRUE, TRUE, 2, 1, 2),
                                                                                                    ('2025-04-22 14:30:00', FALSE, TRUE, 3, 4, 5),
                                                                                                    ('2025-04-22 15:00:00', TRUE, TRUE, 4, 2, 6),
                                                                                                    ('2025-04-23 08:00:00', TRUE, TRUE, 5, 1, 7),
                                                                                                    ('2025-04-23 09:00:00', FALSE, FALSE, 6, 3, 8),
                                                                                                    ('2025-04-23 10:00:00', TRUE, TRUE, 7, 2, 9),
                                                                                                    ('2025-04-23 11:00:00', TRUE, TRUE, 8, 3, 10),
                                                                                                    ('2025-04-23 12:00:00', TRUE, FALSE, 9, 5, 3),
                                                                                                    ('2025-04-23 13:00:00', FALSE, FALSE, 10, 6, 4);
