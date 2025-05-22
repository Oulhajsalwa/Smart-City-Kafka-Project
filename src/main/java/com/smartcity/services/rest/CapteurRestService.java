// CapteurRestService.java
package com.smartcity.services.rest;

import com.smartcity.kafka.KafkaProducerService;
import com.smartcity.models.AirData;
import com.smartcity.models.DechetData;
import com.smartcity.models.EauData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/capteurs")
public class CapteurRestService {
    
    private static final Logger logger = LoggerFactory.getLogger(CapteurRestService.class);
    
    @Autowired
    private KafkaProducerService kafkaProducerService;
    
    @PostMapping("/eau/qualite")
    public ResponseEntity<String> receiveEauQualite(@RequestBody EauData data) {
        try {
            if (data.getTimestamp() == null) {
                data.setTimestamp(LocalDateTime.now());
            }
            
            kafkaProducerService.sendEauData(data);
            logger.info("Données qualité eau reçues via REST: {}", data.getId());
            
            return ResponseEntity.ok("Données eau qualité reçues avec succès");
            
        } catch (Exception e) {
            logger.error("Erreur traitement données eau qualité REST", e);
            return ResponseEntity.badRequest().body("Erreur traitement données: " + e.getMessage());
        }
    }
    
    @PostMapping("/dechet/temperature")
    public ResponseEntity<String> receiveDechetTemperature(@RequestBody DechetData data) {
        try {
            if (data.getTimestamp() == null) {
                data.setTimestamp(LocalDateTime.now());
            }
            
            kafkaProducerService.sendDechetData(data);
            logger.info("Données température déchet reçues via REST: {}", data.getId());
            
            return ResponseEntity.ok("Données température déchet reçues avec succès");
            
        } catch (Exception e) {
            logger.error("Erreur traitement données température déchet REST", e);
            return ResponseEntity.badRequest().body("Erreur traitement données: " + e.getMessage());
        }
    }
    
    @PostMapping("/air/mobile")
    public ResponseEntity<String> receiveAirMobile(@RequestBody AirData data) {
        try {
            if (data.getTimestamp() == null) {
                data.setTimestamp(LocalDateTime.now());
            }
            
            kafkaProducerService.sendAirData(data);
            logger.info("Données air mobile reçues via REST: {}", data.getId());
            
            return ResponseEntity.ok("Données air mobile reçues avec succès");
            
        } catch (Exception e) {
            logger.error("Erreur traitement données air mobile REST", e);
            return ResponseEntity.badRequest().body("Erreur traitement données: " + e.getMessage());
        }
    }
    
    @GetMapping("/status")
    public ResponseEntity<String> getStatus() {
        return ResponseEntity.ok("Service REST capteurs opérationnel");
    }
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("OK");
    }
}