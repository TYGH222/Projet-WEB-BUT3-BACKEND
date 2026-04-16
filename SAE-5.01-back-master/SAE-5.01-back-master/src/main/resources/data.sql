 -- Assurez-vous d'utiliser la bonne base de données
USE test_db_sae5_01;


SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE associations;
SET FOREIGN_KEY_CHECKS = 1;


INSERT INTO associations (name, description, contact_email, website_url, logo_url) VALUES 
('Les Restos du Cœur', 
 'Association loi de 1901 à but non lucratif et reconnue d’utilité publique, fondée par Coluche en 1985. Elle a pour but d’aider et d’apporter une assistance bénévole aux personnes démunies.', 
 'contact@restosducoeur.org', 
 'https://www.restosducoeur.org', 
 'https://upload.wikimedia.org/wikipedia/fr/thumb/4/43/Logo_Restos_du_coeur.svg/1200px-Logo_Restos_du_coeur.svg.png'),

('Secours Populaire', 
 'Le Secours populaire français intervient sur le plan matériel, médical, moral et juridique, auprès des personnes victimes de l’injustice sociale, des calamités naturelles, de la misère.', 
 'contact@secourspopulaire.fr', 
 'https://www.secourspopulaire.fr', 
 'https://upload.wikimedia.org/wikipedia/fr/thumb/5/5e/Secours_populaire_fran%C3%A7ais_%28logo%29.svg/1200px-Secours_populaire_fran%C3%A7ais_%28logo%29.svg.png'),

('Médecins du Monde', 
 'ONG médicale de solidarité internationale qui soigne les populations les plus vulnérables, les victimes de conflits armés, d’émeutes, de catastrophes naturelles.', 
 'donateurs@medecinsdumonde.net', 
 'https://www.medecinsdumonde.org', 
 'https://upload.wikimedia.org/wikipedia/fr/thumb/3/36/Logo_M%C3%A9decins_du_monde.svg/1200px-Logo_M%C3%A9decins_du_monde.svg.png'),

('Croix-Rouge française', 
 'Acteur de référence dans le domaine de l’action humanitaire et sociale. Urgence, secourisme, action sociale, formation et santé.', 
 'contact@croix-rouge.fr', 
 'https://www.croix-rouge.fr', 
 'https://upload.wikimedia.org/wikipedia/fr/thumb/1/13/Logo_Croix-Rouge_fran%C3%A7aise.svg/1200px-Logo_Croix-Rouge_fran%C3%A7aise.svg.png'),

('Emmaüs France', 
 'Mouvement laïque de solidarité présent dans 41 pays. Lutte contre l’exclusion grâce à la récupération d’objets, le réemploi et la vente solidaire.', 
 'contact@emmaus-france.org', 
 'https://emmaus-france.org', 
 'https://upload.wikimedia.org/wikipedia/commons/thumb/e/e6/Logo_Emma%C3%BCs.svg/1200px-Logo_Emma%C3%BCs.svg.png');



SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE missions;
SET FOREIGN_KEY_CHECKS = 1;



INSERT INTO missions (title, start_time, end_time, location, max_volunteers, status, association_id) VALUES 
-- Missions pour Les Restos du Cœur (ID 1)
('Distribution de repas chauds', '2025-12-15 18:30:00', '2025-12-15 21:00:00', 'Place de la République, Paris', 10, 'open', 1),
('Tri des denrées alimentaires', '2025-12-18 09:00:00', '2025-12-18 13:00:00', 'Entrepôt Gennevilliers', 15, 'open', 1),

-- Mission pour Secours Populaire (ID 2)
('Collecte de jouets de Noël', '2025-12-17 10:00:00', '2025-12-17 18:00:00', 'Galeries Lafayette, Paris', 6, 'open', 2),

-- Mission pour Médecins du Monde (ID 3)
('Accueil et orientation au centre de soins', '2025-12-19 14:00:00', '2025-12-19 18:00:00', 'Saint-Denis', 3, 'open', 3),

-- Mission pour Croix-Rouge française (ID 4)
('Maraude sociale en équipe', '2025-12-20 20:00:00', '2025-12-21 00:00:00', 'Paris Centre', 4, 'open', 4),
('Aide logistique vestiboutique', '2025-12-22 13:00:00', '2025-12-22 17:00:00', 'Montreuil', 5, 'open', 4),

-- Mission pour Emmaüs France (ID 5)
('Aide à la vente solidaire', '2025-12-23 09:30:00', '2025-12-23 17:30:00', 'Emmaüs Défi, Paris 19e', 8, 'open', 5);


-- ------------------------------------------------------------
-- Catégories de services (carte)
-- ------------------------------------------------------------
SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE services;
TRUNCATE TABLE service_categories;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO service_categories (name, icon_name, color_code) VALUES
('Alimentaire', 'Utensils', '#ef4444'),
('Hébergement', 'BedDouble', '#3b82f6'),
('Santé', 'HeartPulse', '#22c55e'),
('Hygiène', 'ShowerHead', '#a855f7'),
('Accompagnement', 'HandHelping', '#f59e0b'),
('Vêtements', 'Shirt', '#06b6d4');


-- ------------------------------------------------------------
-- Services (table services)
-- association_id : 1..5 (cf. insert associations ci-dessus)
-- category_id    : 1..6 (cf. insert service_categories ci-dessus)
-- ------------------------------------------------------------

INSERT INTO services (
  title,
  address,
  latitude,
  longitude,
  opening_hours,
  is_24_7,
  phone,
  rating,
  is_available,
  association_id,
  category_id
) VALUES
-- Les Restos du Cœur (1)
('Accueil de jour - Restos du Cœur', '12 Rue du Chemin Vert, 75011 Paris', 48.85778000, 2.37972000, '09:00-17:00', 0, '+33 1 43 55 12 34', 4.6, 1, 1, 5),
('Distribution alimentaire - Restos du Cœur', 'Place de la République, 75003 Paris', 48.86750000, 2.36300000, '18:30-21:00', 0, '+33 1 44 54 90 10', 4.4, 1, 1, 1),

-- Secours Populaire (2)
('Collecte & distribution solidaire - Secours Populaire', '14 Rue des Cloys, 75018 Paris', 48.89221000, 2.34498000, '10:00-18:00', 0, '+33 1 42 64 02 03', 4.2, 1, 2, 1),
('Vestiaire solidaire - Secours Populaire', '5 Rue de Flandre, 75019 Paris', 48.88426000, 2.37098000, '14:00-19:00', 0, '+33 1 40 35 01 02', 4.1, 1, 2, 6),

-- Médecins du Monde (3)
('Centre de soins - Médecins du Monde', '9 Rue de la République, 93200 Saint-Denis', 48.93668000, 2.35707000, '14:00-18:00', 0, '+33 1 48 20 42 34', 4.7, 1, 3, 3),
('Permanence santé mobile - Médecins du Monde', 'Gare de l\'Est, 75010 Paris', 48.87605000, 2.35822000, '19:00-22:00', 0, '+33 1 44 92 10 10', 4.5, 1, 3, 3),

-- Croix-Rouge française (4)
('Vestiboutique - Croix-Rouge', '3 Avenue du Président Wilson, 93100 Montreuil', 48.86304000, 2.44357000, '13:00-17:00', 0, '+33 1 48 57 20 11', 4.3, 1, 4, 6),
('Maraude & point d\'écoute - Croix-Rouge', 'Châtelet, 75001 Paris', 48.85899000, 2.34705000, '20:00-00:00', 0, '+33 1 44 43 11 11', 4.0, 1, 4, 5),
('Douches solidaires - Croix-Rouge', 'Quai de la Rapée, 75012 Paris', 48.84711000, 2.36989000, '08:00-12:00', 0, '+33 1 53 46 20 10', 4.2, 1, 4, 4),

-- Emmaüs France (5)
('Emmaüs Défi - Vente solidaire', '40 Rue Riquet, 75019 Paris', 48.88610000, 2.37673000, '10:00-19:00', 0, '+33 1 40 05 15 05', 4.4, 1, 5, 5),
('Accueil & orientation - Emmaüs', '17 Boulevard de la Villette, 75010 Paris', 48.87522000, 2.36518000, '09:00-16:00', 0, '+33 1 42 02 32 10', 4.1, 1, 5, 5);
