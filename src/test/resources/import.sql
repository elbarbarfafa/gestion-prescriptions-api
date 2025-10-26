-- ===== JEU D'ESSAI - DONNÉES DE TEST =====

-- Insertion des médecins
INSERT INTO medecin (matricule, nom) VALUES ('MED001', 'Dr. Martin DUBOIS'), ('MED002', 'Dr. Sophie BERNARD'), ('MED003', 'Dr. Pierre MOREAU'), ('MED004', 'Dr. Claire PETIT'), ('MED005', 'Dr. Jean-Luc ROUX');
-- Insertion des patients
INSERT INTO patient (numero_securite_sociale, nom) VALUES ('123456789012345', 'MARTIN Pierre'), ('234567890123456', 'DURAND Marie'), ('345678901234567', 'BERNARD Jean'), ('456789012345678', 'PETIT Claire'), ('567890123456789', 'MOREAU Paul'), ('678901234567890', 'ROUSSEAU Anne'), ('789012345678901', 'GARCIA Luis'), ('890123456789012', 'LAURENT Sophie');
-- Insertion des médicaments
INSERT INTO medicament (code, libelle) VALUES ('PARA500', 'Paracétamol 500mg - Antalgique et antipyrétique'), ('IBUP400', 'Ibuprofène 400mg - Anti-inflammatoire non stéroïdien'), ('AMOX1G', 'Amoxicilline 1g - Antibiotique pénicilline'), ('DOLIP1000', 'Doliprane 1000mg - Paracétamol fort dosage'), ('SPIR100', 'Aspirine 100mg - Antiagrégant plaquettaire'), ('OMEP20', 'Oméprazole 20mg - Inhibiteur de la pompe à protons'), ('SIMVA20', 'Simvastatine 20mg - Hypolipémiant'), ('METF850', 'Metformine 850mg - Antidiabétique'), ('LORI10', 'Loratadine 10mg - Antihistaminique'), ('CETO5', 'Cétoprofène 5% gel - Anti-inflammatoire topique');
-- Insertion des consultations
INSERT INTO consultation (date, medecin_matricule, patient_numero_securite_sociale, document_path, document_name, document_type) VALUES ('2024-01-15 09:30:00', 'MED001', '123456789012345', NULL, NULL, NULL), ('2024-01-16 14:15:00', 'MED002', '234567890123456', '/docs/consultation_2.pdf', 'Bilan_DURAND_Marie.pdf', 'application/pdf'), ('2024-01-17 10:45:00', 'MED001', '345678901234567', NULL, NULL, NULL), ('2024-01-18 16:00:00', 'MED003', '456789012345678', NULL, NULL, NULL), ('2024-01-19 11:20:00', 'MED004', '567890123456789', '/docs/consultation_5.pdf', 'Rapport_MOREAU_Paul.pdf', 'application/pdf'), ('2024-01-22 08:45:00', 'MED002', '678901234567890', NULL, NULL, NULL), ('2024-01-23 15:30:00', 'MED005', '789012345678901', NULL, NULL, NULL), ('2024-01-24 13:15:00', 'MED001', '890123456789012', NULL, NULL, NULL), ('2024-01-25 09:00:00', 'MED003', '123456789012345', '/docs/consultation_9.pdf', 'Suivi_MARTIN_Pierre.pdf', 'application/pdf'), ('2024-01-26 17:30:00', 'MED004', '234567890123456', NULL, NULL, NULL), ('2024-02-01 10:15:00', 'MED002', '345678901234567', NULL, NULL, NULL), ('2024-02-02 14:45:00', 'MED005', '456789012345678', NULL, NULL, NULL), ('2024-02-05 11:30:00', 'MED001', '567890123456789', NULL, NULL, NULL), ('2024-02-06 16:15:00', 'MED003', '678901234567890', NULL, NULL, NULL), ('2024-02-07 09:45:00', 'MED004', '789012345678901', '/docs/consultation_15.pdf', 'Examen_GARCIA_Luis.pdf', 'application/pdf');
-- Insertion des prescriptions
-- Consultation 1 (MARTIN Pierre - Douleurs articulaires)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (1, 'IBUP400', 3), (1, 'CETO5', 2);
-- Consultation 2 (DURAND Marie - Infection urinaire)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (2, 'AMOX1G', 3), (2, 'PARA500', 3);
-- Consultation 3 (BERNARD Jean - Fièvre et douleurs)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (3, 'DOLIP1000', 3), (3, 'IBUP400', 2);
-- Consultation 4 (PETIT Claire - Maux de tête)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (4, 'PARA500', 4);
-- Consultation 5 (MOREAU Paul - Diabète et cholestérol)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (5, 'METF850', 2), (5, 'SIMVA20', 1);
-- Consultation 6 (ROUSSEAU Anne - Allergies)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (6, 'LORI10', 1), (6, 'PARA500', 2);
-- Consultation 7 (GARCIA Luis - Problèmes gastriques)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (7, 'OMEP20', 1), (7, 'PARA500', 3);
-- Consultation 8 (LAURENT Sophie - Prévention cardiovasculaire)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (8, 'SPIR100', 1);
-- Consultation 9 (MARTIN Pierre - Suivi)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (9, 'PARA500', 3);
-- Consultation 10 (DURAND Marie - Douleurs musculaires)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (10, 'IBUP400', 2), (10, 'CETO5', 3);
-- Consultation 11 (BERNARD Jean - Infection)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (11, 'AMOX1G', 3), (11, 'OMEP20', 1);
-- Consultation 12 (PETIT Claire - Allergie saisonnière)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (12, 'LORI10', 1);
-- Consultation 13 (MOREAU Paul - Suivi diabète)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (13, 'METF850', 2);
-- Consultation 14 (ROUSSEAU Anne - Douleurs chroniques)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (14, 'DOLIP1000', 2), (14, 'OMEP20', 1);
-- Consultation 15 (GARCIA Luis - Bilan de santé)
INSERT INTO prescription (consultation_numero, medicament_code, nombre_prises) VALUES (15, 'SIMVA20', 1), (15, 'SPIR100', 1);
