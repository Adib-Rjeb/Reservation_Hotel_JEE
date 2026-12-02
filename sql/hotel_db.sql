-- ============================================================================
-- Script de création de la base de données et jeu de données de test
-- Projet : Application web de gestion de réservation d'hôtel (Jakarta EE)
-- Binôme : Abderraouf Talbi & Adib Rjab — FIGL 2 A/B (2026/2027)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS reservation_hotel
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE reservation_hotel;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS historique;
DROP TABLE IF EXISTS reservation;
DROP TABLE IF EXISTS chambre;
DROP TABLE IF EXISTS client;
DROP TABLE IF EXISTS utilisateur;
SET FOREIGN_KEY_CHECKS = 1;

-- ----------------------------------------------------------------------------
-- Table : utilisateur
-- ----------------------------------------------------------------------------
CREATE TABLE utilisateur (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(100) NOT NULL,
  login VARCHAR(50) NOT NULL UNIQUE,
  mot_de_passe VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Table : chambre
-- ----------------------------------------------------------------------------
CREATE TABLE chambre (
  id INT AUTO_INCREMENT PRIMARY KEY,
  numero VARCHAR(20) NOT NULL UNIQUE,
  type VARCHAR(20) NOT NULL,
  capacite INT NOT NULL,
  prix_par_nuit DECIMAL(10,2) NOT NULL,
  etage INT NOT NULL,
  statut VARCHAR(20) NOT NULL,
  photo VARCHAR(255) NULL
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Table : client
-- ----------------------------------------------------------------------------
CREATE TABLE client (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nom VARCHAR(80) NOT NULL,
  prenom VARCHAR(80) NOT NULL,
  email VARCHAR(120) NOT NULL,
  telephone VARCHAR(30) NOT NULL,
  cin VARCHAR(30) NOT NULL UNIQUE
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Table : reservation
-- ----------------------------------------------------------------------------
CREATE TABLE reservation (
  id INT AUTO_INCREMENT PRIMARY KEY,
  client_id INT NOT NULL,
  chambre_id INT NOT NULL,
  date_arrivee DATE NOT NULL,
  date_depart DATE NOT NULL,
  nb_personnes INT NOT NULL,
  statut VARCHAR(20) NOT NULL,
  montant_total DECIMAL(10,2) NOT NULL,
  date_creation DATETIME NOT NULL,
  CONSTRAINT fk_reservation_client FOREIGN KEY (client_id) REFERENCES client(id),
  CONSTRAINT fk_reservation_chambre FOREIGN KEY (chambre_id) REFERENCES chambre(id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- Table : historique (journal des opérations - O6)
-- ----------------------------------------------------------------------------
CREATE TABLE historique (
  id INT AUTO_INCREMENT PRIMARY KEY,
  utilisateur_id INT NOT NULL,
  action VARCHAR(50) NOT NULL,
  entite VARCHAR(255) NOT NULL,
  date_action DATETIME NOT NULL,
  CONSTRAINT fk_historique_utilisateur FOREIGN KEY (utilisateur_id) REFERENCES utilisateur(id)
) ENGINE=InnoDB;

-- ============================================================================
-- Données de test
-- Comptes :
--   admin / admin123  (ADMIN)
--   recep / recep123  (RECEPTIONNISTE)
-- ============================================================================
INSERT INTO utilisateur (id, nom, login, mot_de_passe, role) VALUES
  (1, 'Administrateur', 'admin', '65536:ollwrnNNV0TH66olVb0FvQ==:DhOC/8Bb2V+yoUtWy+rr7WDgHnIvGCLwPvwZJ0sBtqk=', 'ADMIN'),
  (2, 'Réceptionniste', 'recep', '65536:053ml+BsGzdDQ6883+MtpA==:/2n+zfVTdA213xmTxj3knYZJvcFUw42Qgz3E+h0sgUA=', 'RECEPTIONNISTE');

INSERT INTO chambre (id, numero, type, capacite, prix_par_nuit, etage, statut, photo) VALUES
  (1, '101', 'SIMPLE', 1, 120.00, 1, 'DISPONIBLE', '/images/chambre-simple.svg'),
  (2, '102', 'SIMPLE', 1, 130.00, 1, 'DISPONIBLE', '/images/chambre-simple.svg'),
  (3, '201', 'DOUBLE', 2, 190.00, 2, 'DISPONIBLE', '/images/chambre-double.svg'),
  (4, '202', 'DOUBLE', 2, 210.00, 2, 'DISPONIBLE', '/images/chambre-double.svg'),
  (5, '301', 'SUITE', 4, 380.00, 3, 'DISPONIBLE', '/images/chambre-suite.svg'),
  (6, '302', 'SUITE', 4, 420.00, 3, 'MAINTENANCE', '/images/chambre-suite.svg');

INSERT INTO client (id, nom, prenom, email, telephone, cin) VALUES
  (1, 'Ben Ali', 'Youssef', 'youssef.benali@mail.tn', '+216 20 145 789', '09812345'),
  (2, 'Trabelsi', 'Meriem', 'meriem.trabelsi@mail.tn', '+216 52 334 112', '11456789'),
  (3, 'Gharbi', 'Karim', 'karim.gharbi@mail.tn', '+216 98 765 432', '08765432'),
  (4, 'Mansouri', 'Ines', 'ines.mansouri@mail.tn', '+216 24 889 900', '12398745'),
  (5, 'Khelifi', 'Omar', 'omar.khelifi@mail.tn', '+216 55 441 223', 'AB456789');

INSERT INTO reservation (id, client_id, chambre_id, date_arrivee, date_depart, nb_personnes, statut, montant_total, date_creation) VALUES
  (1, 1, 1, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_SUB(CURDATE(), INTERVAL 7 DAY), 1, 'TERMINEE', 360.00, DATE_SUB(NOW(), INTERVAL 12 DAY)),
  (2, 2, 3, DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 2, 'EN_COURS', 570.00, DATE_SUB(NOW(), INTERVAL 3 DAY)),
  (3, 3, 5, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 3, 'EN_COURS', 1140.00, DATE_SUB(NOW(), INTERVAL 2 DAY)),
  (4, 4, 2, DATE_ADD(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 5 DAY), 1, 'CONFIRMEE', 390.00, DATE_SUB(NOW(), INTERVAL 1 DAY)),
  (5, 5, 4, DATE_ADD(CURDATE(), INTERVAL 4 DAY), DATE_ADD(CURDATE(), INTERVAL 8 DAY), 2, 'CONFIRMEE', 840.00, NOW()),
  (6, 1, 3, DATE_ADD(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 2, 'CONFIRMEE', 380.00, NOW()),
  (7, 2, 1, DATE_ADD(CURDATE(), INTERVAL 6 DAY), DATE_ADD(CURDATE(), INTERVAL 9 DAY), 1, 'ANNULEE', 360.00, DATE_SUB(NOW(), INTERVAL 4 DAY)),
  (8, 3, 2, DATE_SUB(CURDATE(), INTERVAL 6 DAY), DATE_SUB(CURDATE(), INTERVAL 4 DAY), 1, 'TERMINEE', 260.00, DATE_SUB(NOW(), INTERVAL 8 DAY)),
  (9, 4, 4, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_SUB(CURDATE(), INTERVAL 2 DAY), 2, 'TERMINEE', 630.00, DATE_SUB(NOW(), INTERVAL 7 DAY)),
  (10, 5, 5, DATE_ADD(CURDATE(), INTERVAL 15 DAY), DATE_ADD(CURDATE(), INTERVAL 18 DAY), 4, 'CONFIRMEE', 1140.00, NOW());

INSERT INTO historique (utilisateur_id, action, entite, date_action) VALUES
  (1, 'CREATION', 'Initialisation des chambres et des comptes', DATE_SUB(NOW(), INTERVAL 5 DAY)),
  (2, 'CREATION', 'Réservation #2 - Trabelsi Meriem (Chambre 201)', DATE_SUB(NOW(), INTERVAL 3 DAY)),
  (2, 'CREATION', 'Réservation #3 - Gharbi Karim (Chambre 301)', DATE_SUB(NOW(), INTERVAL 2 DAY)),
  (2, 'ANNULATION', 'Réservation #7 (Chambre 101)', DATE_SUB(NOW(), INTERVAL 1 DAY));
