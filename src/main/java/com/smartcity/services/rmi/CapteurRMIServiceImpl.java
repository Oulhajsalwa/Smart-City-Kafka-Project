// CapteurRMIServiceImpl.java
package com.smartcity.services.rmi;

import com.smartcity.kafka.KafkaProducerService;
import com.smartcity.models.EnergieData;
import com.smartcity.models.TraficData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDateTime;

@Service
public class CapteurRMIServiceImpl extends UnicastRemoteObject implements CapteurRMIService {
    
    private static final Logger logger = LoggerFactory.getLogger(CapteurRMIServiceImpl.class);
    
    @Autowired
    private KafkaProducerService kafkaProducerService;
    
    public CapteurRMIServiceImpl() throws RemoteException {
        super();
    }
    
    @Override
    public String receiveTemperatureElecData(EnergieData data) throws RemoteException {
        try {
            if (data.getTimestamp() == null) {
                data.setTimestamp(LocalDateTime.now());
            }
            
            kafkaProducerService.sendEnergieData(data);
            logger.info("Données température électrique reçues via RMI: {}", data.getId());
            
            return "Données température électrique reçues avec succès";
            
        } catch (Exception e) {
            logger.error("Erreur traitement données température électrique RMI", e);
            throw new RemoteException("Erreur traitement données: " + e.getMessage());
        }
    }
    
    @Override
    public String receiveTraficCameraData(TraficData data) throws RemoteException {
        try {
            if (data.getTimestamp() == null) {
                data.setTimestamp(LocalDateTime.now());
            }
            
            kafkaProducerService.sendTraficData(data);
            logger.info("Données caméra trafic reçues via RMI: {}", data.getId());
            
            return "Données caméra trafic reçues avec succès";
            
        } catch (Exception e) {
            logger.error("Erreur traitement données caméra trafic RMI", e);
            throw new RemoteException("Erreur traitement données: " + e.getMessage());
        }
    }
    
    @Override
    public String getServiceStatus() throws RemoteException {
        return "Service RMI capteurs opérationnel";
    }
}