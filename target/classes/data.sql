-- Données initiales pour TARIF (si vides)
INSERT INTO TARIF (num_tarif, diplome, categorie, montant)
SELECT 'TAR-001', 'Master / DEA', 'Catégorie A', 500000.00
WHERE NOT EXISTS (SELECT 1 FROM TARIF WHERE num_tarif = 'TAR-001');

INSERT INTO TARIF (num_tarif, diplome, categorie, montant)
SELECT 'TAR-002', 'Licence', 'Catégorie B', 380000.00
WHERE NOT EXISTS (SELECT 1 FROM TARIF WHERE num_tarif = 'TAR-002');

INSERT INTO TARIF (num_tarif, diplome, categorie, montant)
SELECT 'TAR-003', 'BAC', 'Catégorie C', 250000.00
WHERE NOT EXISTS (SELECT 1 FROM TARIF WHERE num_tarif = 'TAR-003');

INSERT INTO TARIF (num_tarif, diplome, categorie, montant)
SELECT 'TAR-004', 'BEPC', 'Catégorie D', 180000.00
WHERE NOT EXISTS (SELECT 1 FROM TARIF WHERE num_tarif = 'TAR-004');

-- Données initiales pour PERSONNE (si vides)
INSERT INTO PERSONNE (im, nom, prenoms, datenais, diplome, contact, statut, situation, nom_conjoint, prenom_conjoint)
SELECT '309563', 'RAKOTO', 'Bernard', '1955-06-15', 'Master / DEA', '0341234567', TRUE, 'marié(e)', 'RAKOTO', 'Marie'
WHERE NOT EXISTS (SELECT 1 FROM PERSONNE WHERE im = '309563');

INSERT INTO PERSONNE (im, nom, prenoms, datenais, diplome, contact, statut, situation, nom_conjoint, prenom_conjoint)
SELECT '309564', 'RANDRIA', 'Jean Pierre', '1950-04-20', 'Licence', '0329876543', TRUE, 'marié(e)', 'RANDRIA', 'Hanta'
WHERE NOT EXISTS (SELECT 1 FROM PERSONNE WHERE im = '309564');

INSERT INTO PERSONNE (im, nom, prenoms, datenais, diplome, contact, statut, situation, nom_conjoint, prenom_conjoint)
SELECT '309565', 'RASOA', 'Jeanne', '1948-11-02', 'BAC', '0331122334', FALSE, 'veuf(ve)', 'RABE', 'Paul'
WHERE NOT EXISTS (SELECT 1 FROM PERSONNE WHERE im = '309565');

-- Données initiales pour CONJOINT
INSERT INTO CONJOINT (num_pension, nom_conjoint, prenom_conjoint, montant)
SELECT 'PEN-CONJ-309565', 'RABE', 'Paul', 100000.00
WHERE NOT EXISTS (SELECT 1 FROM CONJOINT WHERE num_pension = 'PEN-CONJ-309565');

-- Données initiales pour PAYER
INSERT INTO PAYER (im, num_tarif, date_paiement)
SELECT '309563', 'TAR-001', '2023-10-05'
WHERE NOT EXISTS (SELECT 1 FROM PAYER WHERE id = 1);

INSERT INTO PAYER (im, num_tarif, date_paiement)
SELECT '309564', 'TAR-002', '2023-10-12'
WHERE NOT EXISTS (SELECT 1 FROM PAYER WHERE id = 2);

INSERT INTO PAYER (im, num_tarif, date_paiement)
SELECT '309563', 'TAR-001', '2023-11-04'
WHERE NOT EXISTS (SELECT 1 FROM PAYER WHERE id = 3);
