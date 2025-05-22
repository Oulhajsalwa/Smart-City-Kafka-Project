-- init-db.sql
-- Script d'initialisation de la base de données PostgreSQL pour la ville intelligente

-- Création de la base de données (si nécessaire)
-- CREATE DATABASE smartcity;

-- Utilisation de la base smartcity
\c smartcity;

-- Table des types de capteurs
CREATE TABLE IF NOT EXISTS capteur_types (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(50) UNIQUE NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des capteurs
CREATE TABLE IF NOT EXISTS capteurs (
    id VARCHAR(100) PRIMARY KEY,
    type VARCHAR(50) NOT NULL,
    localisation_lat DECIMAL(10,8),
    localisation_lon DECIMAL(11,8),
    status VARCHAR(20) DEFAULT 'ACTIVE',
    derniere_mesure TIMESTAMP,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des seuils d'alerte
CREATE TABLE IF NOT EXISTS seuils (
    id SERIAL PRIMARY KEY,
    capteur_type VARCHAR(50) NOT NULL,
    parametre VARCHAR(50) NOT NULL,
    valeur_min DECIMAL(10,2),
    valeur_max DECIMAL(10,2),
    unite VARCHAR(20),
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(capteur_type, parametre)
);

-- Table des alertes
CREATE TABLE IF NOT EXISTS alertes (
    id SERIAL PRIMARY KEY,
    capteur_id VARCHAR(100) NOT NULL,
    type_alerte VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    valeur_mesure DECIMAL(10,2),
    seuil_depasse DECIMAL(10,2),
    statut VARCHAR(20) DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP,
    resolved_by VARCHAR(100)
);

-- Table des événements système
CREATE TABLE IF NOT EXISTS evenements (
    id SERIAL PRIMARY KEY,
    type_evenement VARCHAR(50) NOT NULL,
    source VARCHAR(100),
    message TEXT NOT NULL,
    niveau VARCHAR(20) DEFAULT 'INFO', -- INFO, WARNING, ERROR, CRITICAL
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des recommandations
CREATE TABLE IF NOT EXISTS recommandations (
    id SERIAL PRIMARY KEY,
    capteur_id VARCHAR(100),
    type_recommandation VARCHAR(50) NOT NULL,
    message TEXT NOT NULL,
    priorite VARCHAR(20) DEFAULT 'MEDIUM', -- LOW, MEDIUM, HIGH, CRITICAL
    statut VARCHAR(20) DEFAULT 'PENDING', -- PENDING, IN_PROGRESS, COMPLETED, REJECTED
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Index pour améliorer les performances
CREATE INDEX IF NOT EXISTS idx_alertes_capteur_id ON alertes(capteur_id);
CREATE INDEX IF NOT EXISTS idx_alertes_created_at ON alertes(created_at);
CREATE INDEX IF NOT EXISTS idx_alertes_statut ON alertes(statut);
CREATE INDEX IF NOT EXISTS idx_capteurs_type ON capteurs(type);
CREATE INDEX IF NOT EXISTS idx_capteurs_status ON capteurs(status);
CREATE INDEX IF NOT EXISTS idx_evenements_type ON evenements(type_evenement);
CREATE INDEX IF NOT EXISTS idx_evenements_created_at ON evenements(created_at);
CREATE INDEX IF NOT EXISTS idx_recommandations_statut ON recommandations(statut);

-- Insertion des types de capteurs
INSERT INTO capteur_types (nom, description) VALUES
('EAU', 'Capteurs de surveillance de la qualité et du débit d''eau'),
('ENERGIE', 'Capteurs de surveillance du réseau électrique'),
('DECHET', 'Capteurs de surveillance des conteneurs de déchets'),
('AIR', 'Capteurs de surveillance de la qualité de l''air'),
('TRAFIC', 'Capteurs de surveillance du trafic routier')
ON CONFLICT (nom) DO NOTHING;

-- Insertion des seuils par défaut
INSERT INTO seuils (capteur_type, parametre, valeur_min, valeur_max, unite, description) VALUES
-- Seuils pour l'eau
('EAU', 'debit', 0.0, 3.0, 'm³/s', 'Débit normal d''eau potable'),
('EAU', 'ph', 6.5, 8.5, 'pH', 'pH acceptable pour l''eau potable'),
('EAU', 'temperature', 5.0, 25.0, '°C', 'Température normale de l''eau'),
('EAU', 'turbidite', 0.0, 4.0, 'NTU', 'Turbidité acceptable'),

-- Seuils pour l'énergie
('ENERGIE', 'tension', 220.0, 240.0, 'V', 'Tension électrique normale'),
('ENERGIE', 'puissance', 0.0, 2000.0, 'kW', 'Puissance électrique normale'),
('ENERGIE', 'temperature', 0.0, 90.0, '°C', 'Température transformateur'),

-- Seuils pour les déchets
('DECHET', 'remplissage', 0.0, 85.0, '%', 'Niveau de remplissage des conteneurs'),
('DECHET', 'temperature', 0.0, 60.0, '°C', 'Température des déchets'),
('DECHET', 'poids', 0.0, 300.0, 'kg', 'Poids maximum des conteneurs'),

-- Seuils pour l'air
('AIR', 'pm2_5', 0.0, 25.0, 'µg/m³', 'Particules fines PM2.5'),
('AIR', 'pm10', 0.0, 50.0, 'µg/m³', 'Particules PM10'),
('AIR', 'no2', 0.0, 40.0, 'µg/m³', 'Dioxyde d''azote'),
('AIR', 'co2', 300.0, 1000.0, 'ppm', 'Dioxyde de carbone'),

-- Seuils pour le trafic
('TRAFIC', 'vitesse', 15.0, 100.0, 'km/h', 'Vitesse normale de circulation'),
('TRAFIC', 'vehicules', 0.0, 200.0, 'nb', 'Nombre de véhicules par période')

ON CONFLICT (capteur_type, parametre) DO NOTHING;

-- Insertion d'événements de démarrage
INSERT INTO evenements (type_evenement, source, message, niveau) VALUES
('SYSTEM_START', 'DATABASE', 'Base de données PostgreSQL initialisée', 'INFO'),
('SYSTEM_START', 'DATABASE', 'Tables et index créés avec succès', 'INFO'),
('SYSTEM_START', 'DATABASE', 'Seuils par défaut configurés', 'INFO');

-- Fonction pour nettoyer les anciennes alertes (optionnel)
CREATE OR REPLACE FUNCTION clean_old_alerts()
RETURNS void AS $
BEGIN
    -- Marquer comme résolues les alertes de plus de 24h
    UPDATE alertes 
    SET statut = 'RESOLVED', resolved_at = CURRENT_TIMESTAMP 
    WHERE statut = 'ACTIVE' 
    AND created_at < (CURRENT_TIMESTAMP - INTERVAL '24 hours');
    
    -- Supprimer les alertes résolues de plus de 7 jours
    DELETE FROM alertes 
    WHERE statut = 'RESOLVED' 
    AND resolved_at < (CURRENT_TIMESTAMP - INTERVAL '7 days');
END;
$ LANGUAGE plpgsql;

-- Fonction pour obtenir les statistiques des capteurs
CREATE OR REPLACE FUNCTION get_capteur_stats()
RETURNS TABLE(
    type_capteur VARCHAR(50),
    total_capteurs BIGINT,
    capteurs_actifs BIGINT,
    derniere_activite TIMESTAMP
) AS $
BEGIN
    RETURN QUERY
    SELECT 
        c.type,
        COUNT(*) as total,
        COUNT(CASE WHEN c.status = 'ACTIVE' THEN 1 END) as actifs,
        MAX(c.derniere_mesure) as derniere
    FROM capteurs c
    GROUP BY c.type
    ORDER BY c.type;
END;
$ LANGUAGE plpgsql;

-- Vue pour les alertes actives avec informations des capteurs
CREATE OR REPLACE VIEW v_alertes_actives AS
SELECT 
    a.id,
    a.capteur_id,
    c.type as capteur_type,
    a.type_alerte,
    a.message,
    a.valeur_mesure,
    a.seuil_depasse,
    a.created_at,
    c.localisation_lat,
    c.localisation_lon
FROM alertes a
JOIN capteurs c ON a.capteur_id = c.id
WHERE a.statut = 'ACTIVE'
ORDER BY a.created_at DESC;

-- Vue pour les recommandations en attente
CREATE OR REPLACE VIEW v_recommandations_pending AS
SELECT 
    r.id,
    r.capteur_id,
    c.type as capteur_type,
    r.type_recommandation,
    r.message,
    r.priorite,
    r.created_at,
    c.localisation_lat,
    c.localisation_lon
FROM recommandations r
LEFT JOIN capteurs c ON r.capteur_id = c.id
WHERE r.statut = 'PENDING'
ORDER BY 
    CASE r.priorite 
        WHEN 'CRITICAL' THEN 1
        WHEN 'HIGH' THEN 2
        WHEN 'MEDIUM' THEN 3
        WHEN 'LOW' THEN 4
    END,
    r.created_at;

-- Trigger pour mettre à jour updated_at automatiquement
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$ LANGUAGE plpgsql;

CREATE TRIGGER update_capteurs_updated_at
    BEFORE UPDATE ON capteurs
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_recommandations_updated_at
    BEFORE UPDATE ON recommandations
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- Insertion d'événement de fin d'initialisation
INSERT INTO evenements (type_evenement, source, message, niveau) VALUES
('SYSTEM_START', 'DATABASE', 'Initialisation complète de la base de données terminée', 'INFO');