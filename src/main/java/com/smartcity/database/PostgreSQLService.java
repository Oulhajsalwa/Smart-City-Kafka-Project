// PostgreSQLService.java
package com.smartcity.database;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.*;
import java.time.LocalDateTime;

@Service
public class PostgreSQLService {
    
    private static final Logger logger = LoggerFactory.getLogger(PostgreSQLService.class);
    
    @Autowired
    private Connection connection;
    
    public void initializeTables() {
        try {
            // Table des seuils d'alerte
            String createSeuilsTable = 
    "CREATE TABLE IF NOT EXISTS seuils (" +
    "id SERIAL PRIMARY KEY, " +
    "capteur_type VARCHAR(50) NOT NULL, " +
    "parametre VARCHAR(50) NOT NULL, " +
    "valeur_min DECIMAL(10,2), " +
    "valeur_max DECIMAL(10,2), " +
    "unite VARCHAR(20), " +
    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
    ")";

            // Table des alertes
            String createAlertesTable = 
    "CREATE TABLE IF NOT EXISTS alertes (" +
    "id SERIAL PRIMARY KEY, " +
    "capteur_id VARCHAR(100) NOT NULL, " +
    "type_alerte VARCHAR(50) NOT NULL, " +
    "message TEXT NOT NULL, " +
    "valeur_mesure DECIMAL(10,2), " +
    "seuil_depasse DECIMAL(10,2), " +
    "statut VARCHAR(20) DEFAULT 'ACTIVE', " +
    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
    "resolved_at TIMESTAMP" +
    ")";

            
            // Table des capteurs
            String createCapteursTable = 
    "CREATE TABLE IF NOT EXISTS capteurs (" +
    "id VARCHAR(100) PRIMARY KEY, " +
    "type VARCHAR(50) NOT NULL, " +
    "localisation_lat DECIMAL(10,8), " +
    "localisation_lon DECIMAL(11,8), " +
    "status VARCHAR(20) DEFAULT 'ACTIVE', " +
    "derniere_mesure TIMESTAMP, " +
    "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
    ")";

            
            PreparedStatement stmt1 = connection.prepareStatement(createSeuilsTable);
            PreparedStatement stmt2 = connection.prepareStatement(createAlertesTable);
            PreparedStatement stmt3 = connection.prepareStatement(createCapteursTable);
            
            stmt1.executeUpdate();
            stmt2.executeUpdate();
            stmt3.executeUpdate();
            
            logger.info("Tables PostgreSQL initialisées avec succès");
            
            // Insérer les seuils par défaut
            insertDefaultThresholds();
            
        } catch (SQLException e) {
            logger.error("Erreur lors de l'initialisation des tables PostgreSQL", e);
        }
    }
    
    private void insertDefaultThresholds() throws SQLException {
        String insertSeuil = "INSERT INTO seuils (capteur_type, parametre, valeur_min, valeur_max, unite)"+
            "VALUES (?, ?, ?, ?, ?) ON CONFLICT DO NOTHING";
        
        PreparedStatement stmt = connection.prepareStatement(insertSeuil);
        
        // Seuils pour l'eau
        stmt.setString(1, "EAU"); stmt.setString(2, "debit"); stmt.setDouble(3, 0.0); stmt.setDouble(4, 3.0); stmt.setString(5, "m³/s"); stmt.executeUpdate();
        stmt.setString(1, "EAU"); stmt.setString(2, "ph"); stmt.setDouble(3, 6.5); stmt.setDouble(4, 8.5); stmt.setString(5, "pH"); stmt.executeUpdate();
        stmt.setString(1, "EAU"); stmt.setString(2, "temperature"); stmt.setDouble(3, 5.0); stmt.setDouble(4, 25.0); stmt.setString(5, "°C"); stmt.executeUpdate();
        
        // Seuils pour l'énergie
        stmt.setString(1, "ENERGIE"); stmt.setString(2, "tension"); stmt.setDouble(3, 220.0); stmt.setDouble(4, 240.0); stmt.setString(5, "V"); stmt.executeUpdate();
        stmt.setString(1, "ENERGIE"); stmt.setString(2, "temperature"); stmt.setDouble(3, 0.0); stmt.setDouble(4, 90.0); stmt.setString(5, "°C"); stmt.executeUpdate();
        
        // Seuils pour les déchets
        stmt.setString(1, "DECHET"); stmt.setString(2, "remplissage"); stmt.setDouble(3, 0.0); stmt.setDouble(4, 85.0); stmt.setString(5, "%"); stmt.executeUpdate();
        stmt.setString(1, "DECHET"); stmt.setString(2, "temperature"); stmt.setDouble(3, 0.0); stmt.setDouble(4, 60.0); stmt.setString(5, "°C"); stmt.executeUpdate();
        
        // Seuils pour l'air
        stmt.setString(1, "AIR"); stmt.setString(2, "pm2_5"); stmt.setDouble(3, 0.0); stmt.setDouble(4, 25.0); stmt.setString(5, "µg/m³"); stmt.executeUpdate();
        stmt.setString(1, "AIR"); stmt.setString(2, "pm10"); stmt.setDouble(3, 0.0); stmt.setDouble(4, 50.0); stmt.setString(5, "µg/m³"); stmt.executeUpdate();
        
        // Seuils pour le trafic
        stmt.setString(1, "TRAFIC"); stmt.setString(2, "vitesse"); stmt.setDouble(3, 15.0); stmt.setDouble(4, 100.0); stmt.setString(5, "km/h"); stmt.executeUpdate();
        
        logger.info("Seuils par défaut insérés");
    }
    
    public void saveAlerte(String capteurId, String typeAlerte, String message, 
                          Double valeurMesure, Double seuilDepasse) {
        try {
            String sql = "INSERT INTO alertes (capteur_id, type_alerte, message, valeur_mesure, seuil_depasse)"+
                "VALUES (?, ?, ?, ?, ?)";
            
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, capteurId);
            stmt.setString(2, typeAlerte);
            stmt.setString(3, message);
            stmt.setDouble(4, valeurMesure);
            stmt.setDouble(5, seuilDepasse);
            
            stmt.executeUpdate();
            logger.info("Alerte sauvegardée: {} - {}", capteurId, message);
            
        } catch (SQLException e) {
            logger.error("Erreur lors de la sauvegarde de l'alerte", e);
        }
    }
    
    public void updateCapteurStatus(String capteurId, String type, Double lat, Double lon) {
        try {
            String sql = "INSERT INTO capteurs (id, type, localisation_lat, localisation_lon, derniere_mesure)"+ 
                "VALUES (?, ?, ?, ?, ?)"+ 
                "ON CONFLICT (id) DO UPDATE SET" +
                    "derniere_mesure = EXCLUDED.derniere_mesure,"+
                    "localisation_lat = EXCLUDED.localisation_lat,"+
                    "localisation_lon = EXCLUDED.localisation_lon";
            
            PreparedStatement stmt = connection.prepareStatement(sql);
            stmt.setString(1, capteurId);
            stmt.setString(2, type);
            stmt.setDouble(3, lat != null ? lat : 0.0);
            stmt.setDouble(4, lon != null ? lon : 0.0);
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            logger.error("Erreur lors de la mise à jour du capteur", e);
        }
    }
}