// InfluxDBService.java
package com.smartcity.database;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.WriteApi;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import com.smartcity.models.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.Instant;

@Service
public class InfluxDBService {
    
    private static final Logger logger = LoggerFactory.getLogger(InfluxDBService.class);
    
    @Autowired
    private InfluxDBClient influxDBClient;
    
    @Value("${influxdb.bucket}")
    private String bucket;
    
    @Value("${influxdb.org}")
    private String org;
    
    public void saveEauData(EauData data) {
        try (WriteApi writeApi = influxDBClient.getWriteApi()) {
            Point point = Point.measurement("eau")
                .addTag("capteur_id", data.getId())
                .addTag("type", data.getType())
                .time(Instant.now(), WritePrecision.NS);
            
            if (data.getValeur() != null) {
                point.addField("debit", data.getValeur());
            }
            if (data.getPh() != null) {
                point.addField("ph", data.getPh());
            }
            if (data.getTemperature() != null) {
                point.addField("temperature", data.getTemperature());
            }
            if (data.getTurbidite() != null) {
                point.addField("turbidite", data.getTurbidite());
            }
            if (data.getLocalisation() != null && data.getLocalisation().length >= 2) {
                point.addField("latitude", data.getLocalisation()[0]);
                point.addField("longitude", data.getLocalisation()[1]);
            }
            
            writeApi.writePoint(bucket, org, point);
            logger.debug("Données eau sauvegardées: {}", data.getId());
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde des données eau", e);
        }
    }
    
    public void saveEnergieData(EnergieData data) {
        try (WriteApi writeApi = influxDBClient.getWriteApi()) {
            Point point = Point.measurement("energie")
                .addTag("capteur_id", data.getId())
                .addTag("type", data.getType())
                .time(Instant.now(), WritePrecision.NS);
            
            if (data.getPuissance() != null) {
                point.addField("puissance", data.getPuissance());
            }
            if (data.getTension() != null) {
                point.addField("tension", data.getTension());
            }
            if (data.getTemperature() != null) {
                point.addField("temperature", data.getTemperature());
            }
            if (data.getSeuilCritique() != null) {
                point.addField("seuil_critique", data.getSeuilCritique());
            }
            
            writeApi.writePoint(bucket, org, point);
            logger.debug("Données énergie sauvegardées: {}", data.getId());
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde des données énergie", e);
        }
    }
    
    public void saveDechetData(DechetData data) {
        try (WriteApi writeApi = influxDBClient.getWriteApi()) {
            Point point = Point.measurement("dechet")
                .addTag("capteur_id", data.getId())
                .addTag("type", data.getType())
                .time(Instant.now(), WritePrecision.NS);
            
            if (data.getRemplissage() != null) {
                point.addField("remplissage", data.getRemplissage());
            }
            if (data.getPoids() != null) {
                point.addField("poids", data.getPoids());
            }
            if (data.getTemperature() != null) {
                point.addField("temperature", data.getTemperature());
            }
            if (data.getSeuilAlerte() != null) {
                point.addField("seuil_alerte", data.getSeuilAlerte());
            }
            
            writeApi.writePoint(bucket, org, point);
            logger.debug("Données déchet sauvegardées: {}", data.getId());
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde des données déchet", e);
        }
    }
    
    public void saveAirData(AirData data) {
        try (WriteApi writeApi = influxDBClient.getWriteApi()) {
            Point point = Point.measurement("air")
                .addTag("capteur_id", data.getId())
                .addTag("type", data.getType())
                .time(Instant.now(), WritePrecision.NS);
            
            if (data.getPm2_5() != null) {
                point.addField("pm2_5", data.getPm2_5());
            }
            if (data.getPm10() != null) {
                point.addField("pm10", data.getPm10());
            }
            if (data.getNo2() != null) {
                point.addField("no2", data.getNo2());
            }
            if (data.getCo2() != null) {
                point.addField("co2", data.getCo2());
            }
            if (data.getPosition() != null && data.getPosition().length >= 2) {
                point.addField("latitude", data.getPosition()[0]);
                point.addField("longitude", data.getPosition()[1]);
            }
            
            writeApi.writePoint(bucket, org, point);
            logger.debug("Données air sauvegardées: {}", data.getId());
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde des données air", e);
        }
    }
    
    public void saveTraficData(TraficData data) {
        try (WriteApi writeApi = influxDBClient.getWriteApi()) {
            Point point = Point.measurement("trafic")
                .addTag("capteur_id", data.getId())
                .addTag("type", data.getType())
                .addTag("voie", data.getVoie() != null ? data.getVoie() : "inconnu")
                .time(Instant.now(), WritePrecision.NS);
            
            if (data.getVehicules() != null) {
                point.addField("vehicules", data.getVehicules());
            }
            if (data.getVitesseMoyenne() != null) {
                point.addField("vitesse_moyenne", data.getVitesseMoyenne());
            }
            if (data.getAccident() != null) {
                point.addField("accident", data.getAccident() ? 1 : 0);
            }
            if (data.getCongestion() != null) {
                point.addField("congestion", data.getCongestion() ? 1 : 0);
            }
            
            writeApi.writePoint(bucket, org, point);
            logger.debug("Données trafic sauvegardées: {}", data.getId());
        } catch (Exception e) {
            logger.error("Erreur lors de la sauvegarde des données trafic", e);
        }
    }
}