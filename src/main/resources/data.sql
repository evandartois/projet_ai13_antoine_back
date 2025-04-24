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
                             first_login BOOLEAN DEFAULT TRUE,
                             avatar_url TEXT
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
                       duree INT,
                       admin_canal BIGINT,
                       FOREIGN KEY (admin_canal) REFERENCES user_entity(id) ON DELETE SET NULL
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
--  DONNÉES DE TEST : USERS (20)
-- =============================
-- =============================
--  DONNÉES DE TEST : USERS (20)
-- =============================
INSERT INTO user_entity (first_name, last_name, mail, password, admin, active, first_login, avatar_url) VALUES
                                                                                                            ('Julie', 'Lemoine', 'julie@mail.com', 'pw1', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=julie@mail.com'),
                                                                                                            ('Paul', 'Renard', 'paul@mail.com', 'pw2', TRUE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=paul@mail.com'),
                                                                                                            ('Alice', 'Granger', 'alice@mail.com', 'pw3', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=alice@mail.com'),
                                                                                                            ('Nicolas', 'Marchand', 'nicolas@mail.com', 'pw4', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=nicolas@mail.com'),
                                                                                                            ('Camille', 'Dubois', 'camille@mail.com', 'pw5', TRUE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=camille@mail.com'),
                                                                                                            ('Antoine', 'Petit', 'antoine@mail.com', 'pw6', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=antoine@mail.com'),
                                                                                                            ('Chloé', 'Charpentier', 'chloe@mail.com', 'pw7', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=chloe@mail.com'),
                                                                                                            ('David', 'Fernandez', 'david@mail.com', 'pw8', TRUE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=david@mail.com'),
                                                                                                            ('Laura', 'Leroy', 'laura@mail.com', 'pw9', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=laura@mail.com'),
                                                                                                            ('Maxime', 'Picard', 'maxime@mail.com', 'pw10', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=maxime@mail.com'),
                                                                                                            ('Lucie', 'Vallet', 'lucie@mail.com', 'pw11', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=lucie@mail.com'),
                                                                                                            ('Simon', 'Morel', 'simon@mail.com', 'pw12', TRUE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=simon@mail.com'),
                                                                                                            ('Sabrina', 'Benoit', 'sabrina@mail.com', 'pw13', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=sabrina@mail.com'),
                                                                                                            ('Tom', 'Riviere', 'tom@mail.com', 'pw14', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=tom@mail.com'),
                                                                                                            ('Eva', 'Carpentier', 'eva@mail.com', 'pw15', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=eva@mail.com'),
                                                                                                            ('Olivier', 'Vidal', 'olivier@mail.com', 'pw16', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=olivier@mail.com'),
                                                                                                            ('Isabelle', 'Robert', 'isabelle@mail.com', 'pw17', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=isabelle@mail.com'),
                                                                                                            ('Matthieu', 'Lopez', 'matthieu@mail.com', 'pw18', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=matthieu@mail.com'),
                                                                                                            ('Nina', 'Giraud', 'nina@mail.com', 'pw19', TRUE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=nina@mail.com'),
                                                                                                            ('Julien', 'Colin', 'julien@mail.com', 'pw20', FALSE, TRUE, TRUE, 'https://i.pravatar.cc/100?u=julien@mail.com');

-- =============================
--  DONNÉES DE TEST : CANAUX (20)
-- =============================
INSERT INTO canal (titre, description, date_creation, horaire, duree, admin_canal) VALUES
                                                                                       ('Général', 'Discussion libre', '2025-05-01 09:00:00', '2025-05-01 09:00:00', 60, 1),
                                                                                       ('Backend', 'Développement Backend', '2025-05-02 10:00:00', '2025-05-02 10:00:00', 90, 2),
                                                                                       ('UI/UX', 'Design discussions', '2025-05-03 14:00:00', '2025-05-03 14:00:00', 60, 3),
                                                                                       ('Marketing', 'Stratégies Marketing', '2025-05-04 11:00:00', '2025-05-04 11:00:00', 75, 4),
                                                                                       ('DevOps', 'CI/CD pipelines', '2025-05-05 13:00:00', '2025-05-05 13:00:00', 80, 5),
                                                                                       ('Sprints', 'Réunions Sprint', '2025-05-06 15:00:00', '2025-05-06 15:00:00', 45, 6),
                                                                                       ('Tests', 'Tests unitaires & e2e', '2025-05-07 08:30:00', '2025-05-07 08:30:00', 50, 7),
                                                                                       ('Frontend', 'React/Vue discussions', '2025-05-08 16:00:00', '2025-05-08 16:00:00', 70, 8),
                                                                                       ('Release', 'Release planning', '2025-05-09 12:00:00', '2025-05-09 12:00:00', 60, 9),
                                                                                       ('Support', 'Gestion tickets', '2025-05-10 17:00:00', '2025-05-10 17:00:00', 40, 10),
                                                                                       ('Social', 'Évènements internes', '2025-05-11 10:00:00', '2025-05-11 10:00:00', 45, 11),
                                                                                       ('RH', 'Recrutement', '2025-05-12 11:00:00', '2025-05-12 11:00:00', 60, 12),
                                                                                       ('Finance', 'Suivi budget', '2025-05-13 15:00:00', '2025-05-13 15:00:00', 75, 13),
                                                                                       ('Qualité', 'Amélioration continue', '2025-05-14 14:00:00', '2025-05-14 14:00:00', 50, 14),
                                                                                       ('Analytics', 'Données utilisateur', '2025-05-15 10:30:00', '2025-05-15 10:30:00', 40, 15),
                                                                                       ('Mobile', 'App mobile', '2025-05-16 09:30:00', '2025-05-16 09:30:00', 60, 16),
                                                                                       ('International', 'Stratégie globale', '2025-05-17 14:30:00', '2025-05-17 14:30:00', 90, 17),
                                                                                       ('Légal', 'Conformité & RGPD', '2025-05-18 13:15:00', '2025-05-18 13:15:00', 30, 18),
                                                                                       ('Accessibilité', 'Standards WAI', '2025-05-19 15:30:00', '2025-05-19 15:30:00', 40, 19),
                                                                                       ('Innovation', 'Tech & veille', '2025-05-20 11:00:00', '2025-05-20 11:00:00', 60, 20);

-- =============================
--  DONNÉES DE TEST : INVITATIONS (20)
-- =============================
INSERT INTO invitation (date_invitation, accepte, vu, canal_id, expediteur_id, destinataire_id) VALUES
                                                                                                    ('2025-05-01 10:00:00', TRUE, TRUE, 1, 1, 2),
                                                                                                    ('2025-05-02 11:00:00', FALSE, FALSE, 2, 2, 3),
                                                                                                    ('2025-05-03 09:30:00', TRUE, TRUE, 3, 3, 4),
                                                                                                    ('2025-05-04 13:00:00', FALSE, TRUE, 4, 4, 5),
                                                                                                    ('2025-05-05 12:00:00', TRUE, TRUE, 8, 8, 6),
                                                                                                    ('2025-05-06 14:00:00', TRUE, TRUE, 6, 6, 7),
                                                                                                    ('2025-05-07 15:30:00', FALSE, FALSE, 7, 7, 8),
                                                                                                    ('2025-05-08 09:00:00', TRUE, TRUE, 8, 8, 9),
                                                                                                    ('2025-05-09 16:30:00', TRUE, FALSE, 9, 9, 10),
                                                                                                    ('2025-05-10 18:00:00', FALSE, FALSE, 10, 10, 11),
                                                                                                    ('2025-05-11 10:30:00', TRUE, TRUE, 11, 17, 12),
                                                                                                    ('2025-05-12 09:15:00', TRUE, TRUE, 12, 12, 13),
                                                                                                    ('2025-05-13 11:00:00', FALSE, TRUE, 17, 17, 14),
                                                                                                    ('2025-05-14 10:00:00', TRUE, TRUE, 14, 14, 15),
                                                                                                    ('2025-05-15 14:00:00', TRUE, TRUE, 15, 15, 16),
                                                                                                    ('2025-05-16 13:00:00', FALSE, FALSE, 16, 16, 17),
                                                                                                    ('2025-05-17 15:45:00', TRUE, TRUE, 17, 17, 18),
                                                                                                    ('2025-05-18 09:00:00', FALSE, TRUE, 18, 18, 19),
                                                                                                    ('2025-05-19 16:30:00', TRUE, TRUE, 19, 19, 20),
                                                                                                    ('2025-05-20 17:45:00', FALSE, FALSE, 20, 20, 1);
