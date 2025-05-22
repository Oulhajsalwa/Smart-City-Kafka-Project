// RMIConfig.java
package com.smartcity.config;

import com.smartcity.services.rmi.CapteurRMIServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

@Configuration
public class RMIConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(RMIConfig.class);
    
    @Autowired
    private CapteurRMIServiceImpl capteurRMIService;
    
    @Value("${rmi.port:1099}")
    private int rmiPort;
    
    @Value("${rmi.host:localhost}")
    private String rmiHost;
    
    @PostConstruct
    public void init() {
        try {
            // Créer ou obtenir le registre RMI
            Registry registry;
            try {
                registry = LocateRegistry.createRegistry(rmiPort);
                logger.info("Registre RMI créé sur le port {}", rmiPort);
            } catch (Exception e) {
                registry = LocateRegistry.getRegistry(rmiHost, rmiPort);
                logger.info("Registre RMI existant utilisé sur {}:{}", rmiHost, rmiPort);
            }
            
            // Enregistrer le service
            registry.rebind("CapteurRMIService", capteurRMIService);
            logger.info("Service RMI enregistré: CapteurRMIService");
            
        } catch (Exception e) {
            logger.error("Erreur lors de l'initialisation du service RMI", e);
        }
    }
}