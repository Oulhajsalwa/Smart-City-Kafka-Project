// AnalyticsEngine.java
package com.smartcity.analytics;

import com.smartcity.database.PostgreSQLService;
import com.smartcity.kafka.KafkaProducerService;
import com.smartcity.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class AnalyticsEngine {
    
    private static final Logger logger = LoggerFactory.getLogger(AnalyticsEngine.class);
    
    @Autowired
    private PostgreSQLService postgreSQLService;
    
    @Autowired
    private KafkaProducerService kafkaProducerService;
    
    // Seuils configurables
    @Value("${seuil.eau.debit.max:3.0}")
    private Double seuilEauDebitMax;
    
    @Value("${seuil.eau.ph.min:6.5}")
    private Double seuilEauPhMin;
    
    @Value("${seuil.eau.ph.max:8.5}")
    private Double seuilEauPhMax;
    
    @Value("${seuil.energie.tension.min:220}")
    private Double seuilEnergieTensionMin;
    
    @Value("${seuil.energie.tension.max:240}")
    private Double seuilEnergieTensionMax;
    
    @Value("${seuil.dechet.remplissage.max:85.0}")
    private Double seuilDechetRemplissageMax;
    
    @Value("${seuil.air.pm2_5.max:25.0}")
    private Double seuilAirPm25Max;
    
    @Value("${seuil.air.pm10.max:50.0}")
    private Double seuilAirPm10Max;
    
    @Value("${seuil.trafic.vitesse.min:15.0}")
    private Double seuilTraficVitesseMin;
    
    public void analyzeEauData(EauData data) {
        try {
            // Analyse du débit d'eau
            if (data.getValeur() != null && data.getValeur() > seuilEauDebitMax) {
                String message = String.format(
                    "ALERTE EAU - Débit élevé détecté! Capteur: %s, Valeur: %.2f m³/s (seuil: %.2f)", 
                    data.getId(), data.getValeur(), seuilEauDebitMax
                );
                triggerAlerte(data.getId(), "DEBIT_ELEVE", message, data.getValeur(), seuilEauDebitMax);
            }
            
            // Analyse du pH
            if (data.getPh() != null) {
                if (data.getPh() < seuilEauPhMin || data.getPh() > seuilEauPhMax) {
                    String message = String.format(
                        "ALERTE EAU - pH anormal! Capteur: %s, pH: %.2f (normal: %.1f-%.1f)", 
                        data.getId(), data.getPh(), seuilEauPhMin, seuilEauPhMax
                    );
                    triggerAlerte(data.getId(), "PH_ANORMAL", message, data.getPh(), 
                                data.getPh() < seuilEauPhMin ? seuilEauPhMin : seuilEauPhMax);
                }
            }
            
            // Analyse de la température
            if (data.getTemperature() != null && (data.getTemperature() < 5.0 || data.getTemperature() > 25.0)) {
                String message = String.format(
                    "ALERTE EAU - Température anormale! Capteur: %s, Température: %.1f°C", 
                    data.getId(), data.getTemperature()
                );
                triggerAlerte(data.getId(), "TEMPERATURE_ANORMALE", message, data.getTemperature(), 25.0);
            }
            
            // Mise à jour du statut du capteur
            Double[] loc = data.getLocalisation();
            postgreSQLService.updateCapteurStatus(data.getId(), "EAU", 
                                                 loc != null && loc.length > 0 ? loc[0] : null,
                                                 loc != null && loc.length > 1 ? loc[1] : null);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'analyse des données eau: {}", data.getId(), e);
        }
    }
    
    public void analyzeEnergieData(EnergieData data) {
        try {
            // Analyse de la tension
            if (data.getTension() != null) {
                if (data.getTension() < seuilEnergieTensionMin || data.getTension() > seuilEnergieTensionMax) {
                    String message = String.format(
                        "ALERTE ENERGIE - Tension anormale! Capteur: %s, Tension: %.1fV (normal: %.0f-%.0fV)", 
                        data.getId(), data.getTension(), seuilEnergieTensionMin, seuilEnergieTensionMax
                    );
                    triggerAlerte(data.getId(), "TENSION_ANORMALE", message, data.getTension(),
                                data.getTension() < seuilEnergieTensionMin ? seuilEnergieTensionMin : seuilEnergieTensionMax);
                }
            }
            
            // Analyse de la température des transformateurs
            if (data.getTemperature() != null && data.getSeuilCritique() != null) {
                if (data.getTemperature() > data.getSeuilCritique()) {
                    String message = String.format(
                        "ALERTE CRITIQUE - Surchauffe transformateur! Capteur: %s, Température: %.1f°C (critique: %.1f°C)", 
                        data.getId(), data.getTemperature(), data.getSeuilCritique()
                    );
                    triggerAlerte(data.getId(), "SURCHAUFFE_CRITIQUE", message, data.getTemperature(), data.getSeuilCritique());
                }
            }
            
            // Analyse de la puissance
            if (data.getPuissance() != null && data.getPuissance() > 2000.0) {
                String message = String.format(
                    "INFO ENERGIE - Forte consommation détectée! Capteur: %s, Puissance: %.0fkW", 
                    data.getId(), data.getPuissance()
                );
                logger.info(message);
            }
            
            postgreSQLService.updateCapteurStatus(data.getId(), "ENERGIE", null, null);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'analyse des données énergie: {}", data.getId(), e);
        }
    }
    
    public void analyzeDechetData(DechetData data) {
        try {
            // Analyse du remplissage
            if (data.getRemplissage() != null && data.getRemplissage() > seuilDechetRemplissageMax) {
                String message = String.format(
                    "ALERTE DECHET - Conteneur plein! Capteur: %s, Remplissage: %.1f%% (seuil: %.1f%%)", 
                    data.getId(), data.getRemplissage(), seuilDechetRemplissageMax
                );
                triggerAlerte(data.getId(), "CONTENEUR_PLEIN", message, data.getRemplissage(), seuilDechetRemplissageMax);
                
                // Générer une recommandation
                String recommandation = String.format(
                    "RECOMMANDATION - Planifier la collecte du conteneur %s (remplissage: %.1f%%)", 
                    data.getId(), data.getRemplissage()
                );
                kafkaProducerService.sendAlerte(recommandation);
            }
            
            // Analyse de la température
            if (data.getTemperature() != null && data.getSeuilAlerte() != null) {
                if (data.getTemperature() > data.getSeuilAlerte()) {
                    String message = String.format(
                        "ALERTE DECHET - Température élevée! Capteur: %s, Température: %.1f°C (seuil: %.1f°C)", 
                        data.getId(), data.getTemperature(), data.getSeuilAlerte()
                    );
                    triggerAlerte(data.getId(), "TEMPERATURE_ELEVEE", message, data.getTemperature(), data.getSeuilAlerte());
                }
            }
            
            postgreSQLService.updateCapteurStatus(data.getId(), "DECHET", null, null);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'analyse des données déchet: {}", data.getId(), e);
        }
    }
    
    public void analyzeAirData(AirData data) {
        try {
            // Analyse des particules PM2.5
            if (data.getPm2_5() != null && data.getPm2_5() > seuilAirPm25Max) {
                String message = String.format(
                    "ALERTE AIR - Niveau PM2.5 élevé! Capteur: %s, PM2.5: %.1f µg/m³ (seuil: %.1f)", 
                    data.getId(), data.getPm2_5(), seuilAirPm25Max
                );
                triggerAlerte(data.getId(), "PM25_ELEVE", message, data.getPm2_5(), seuilAirPm25Max);
            }
            
            // Analyse des particules PM10
            if (data.getPm10() != null && data.getPm10() > seuilAirPm10Max) {
                String message = String.format(
                    "ALERTE AIR - Niveau PM10 élevé! Capteur: %s, PM10: %.1f µg/m³ (seuil: %.1f)", 
                    data.getId(), data.getPm10(), seuilAirPm10Max
                );
                triggerAlerte(data.getId(), "PM10_ELEVE", message, data.getPm10(), seuilAirPm10Max);
            }
            
            // Analyse du CO2
            if (data.getCo2() != null && data.getCo2() > 1000.0) {
                String message = String.format(
                    "INFO AIR - Niveau CO2 notable! Capteur: %s, CO2: %.0f ppm", 
                    data.getId(), data.getCo2()
                );
                logger.info(message);
            }
            
            Double[] pos = data.getPosition();
            postgreSQLService.updateCapteurStatus(data.getId(), "AIR", 
                                                 pos != null && pos.length > 0 ? pos[0] : null,
                                                 pos != null && pos.length > 1 ? pos[1] : null);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'analyse des données air: {}", data.getId(), e);
        }
    }
    
    public void analyzeTraficData(TraficData data) {
        try {
            // Analyse de la vitesse moyenne
            if (data.getVitesseMoyenne() != null && data.getVitesseMoyenne() < seuilTraficVitesseMin) {
                String message = String.format(
                    "ALERTE TRAFIC - Circulation ralentie! Capteur: %s, Vitesse: %.1f km/h (seuil: %.1f) - %s", 
                    data.getId(), data.getVitesseMoyenne(), seuilTraficVitesseMin, data.getVoie()
                );
                triggerAlerte(data.getId(), "CIRCULATION_RALENTIE", message, data.getVitesseMoyenne(), seuilTraficVitesseMin);
            }
            
            // Détection d'accidents
            if (data.getAccident() != null && data.getAccident()) {
                String message = String.format(
                    "ALERTE CRITIQUE - Accident détecté! Capteur: %s - %s", 
                    data.getId(), data.getVoie()
                );
                triggerAlerte(data.getId(), "ACCIDENT_DETECTE", message, 1.0, 0.0);
            }
            
            // Détection de congestion
            if (data.getCongestion() != null && data.getCongestion()) {
                String message = String.format(
                    "ALERTE TRAFIC - Congestion détectée! Capteur: %s, Véhicules: %d - %s", 
                    data.getId(), data.getVehicules(), data.getVoie()
                );
                triggerAlerte(data.getId(), "CONGESTION", message, data.getVehicules().doubleValue(), 100.0);
                
                // Générer une recommandation
                String recommandation = String.format(
                    "RECOMMANDATION - Ajuster la signalisation sur %s (congestion détectée)", 
                    data.getVoie()
                );
                kafkaProducerService.sendAlerte(recommandation);
            }
            
            postgreSQLService.updateCapteurStatus(data.getId(), "TRAFIC", null, null);
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'analyse des données trafic: {}", data.getId(), e);
        }
    }
    
    private void triggerAlerte(String capteurId, String typeAlerte, String message, 
                              Double valeurMesure, Double seuilDepasse) {
        try {
            // Sauvegarder l'alerte en base
            postgreSQLService.saveAlerte(capteurId, typeAlerte, message, valeurMesure, seuilDepasse);
            
            // Envoyer l'alerte via Kafka
            kafkaProducerService.sendAlerte(message);
            
            logger.warn("ALERTE GÉNÉRÉE: {}", message);
            
        } catch (Exception e) {
            logger.error("Erreur lors du déclenchement de l'alerte", e);
        }
    }
}