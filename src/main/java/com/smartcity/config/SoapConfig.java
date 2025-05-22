// SoapConfig.java
package com.smartcity.config;

import com.smartcity.services.soap.CapteurSoapServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import jakarta.xml.ws.Endpoint;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Configuration
public class SoapConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(SoapConfig.class);
    
    @Autowired
    private CapteurSoapServiceImpl capteurSoapService;
    
    @PostConstruct
    public void init() {
        try {
            String address = "http://localhost:8085/soap/capteurs";
            Endpoint.publish(address, capteurSoapService);
            logger.info("Service SOAP publié sur: {}", address);
        } catch (Exception e) {
            logger.error("Erreur lors de la publication du service SOAP", e);
        }
    }
}