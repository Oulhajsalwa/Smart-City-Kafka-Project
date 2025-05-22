// CapteurSoapServiceImpl.java
package com.smartcity.services.soap;

import com.smartcity.kafka.KafkaProducerService;
import com.smartcity.models.AirData;
import com.smartcity.models.EnergieData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.jws.WebService;
import java.time.LocalDateTime;

@WebService(endpointInterface = "com.smartcity.services.soap.CapteurSoapService")
@Service
public class CapteurSoapServiceImpl implements CapteurSoapService {
    
    private static final Logger logger = LoggerFactory.getLogger(CapteurSoapServiceImpl.class);
    
    @Autowired
    private KafkaProducerService kafkaProducerService;
    
    @Override
    public String receiveEnergieData(EnergieData data) {
        try {
            if (data.getTimestamp() == null) {
                data.setTimestamp(LocalDateTime.now());
            }
            
            kafkaProducerService.sendEnergieData(data);
            logger.info("Données énergie reçues via SOAP: {}", data.getId());
            
            return "Données énergie reçues avec succès";
            
        } catch (Exception e) {
            logger.error("Erreur traitement données énergie SOAP", e);
            return "Erreur traitement données: " + e.getMessage();
        }
    }
    
    @Override
    public String receiveAirStationData(AirData data) {
        try {
            if (data.getTimestamp() == null) {
                data.setTimestamp(LocalDateTime.now());
            }
            
            kafkaProducerService.sendAirData(data);
            logger.info("Données station air reçues via SOAP: {}", data.getId());
            
            return "Données station air reçues avec succès";
            
        } catch (Exception e) {
            logger.error("Erreur traitement données station air SOAP", e);
            return "Erreur traitement données: " + e.getMessage();
        }
    }
    
    @Override
    public String getServiceStatus() {
        return "Service SOAP capteurs opérationnel";
    }
}