// SmartCityApplication.java
package com.smartcity;

import com.smartcity.database.PostgreSQLService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class SmartCityApplication implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(SmartCityApplication.class);
    
    @Autowired
    private PostgreSQLService postgreSQLService;
    
    public static void main(String[] args) {
        logger.info("=== DÉMARRAGE DU SYSTÈME VILLE INTELLIGENTE ===");
        SpringApplication.run(SmartCityApplication.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("Initialisation des services de la ville intelligente...");
        
        // Initialiser les tables PostgreSQL
        postgreSQLService.initializeTables();
        
        logger.info("=== SYSTÈME VILLE INTELLIGENTE OPÉRATIONNEL ===");
        logger.info("Services disponibles:");
        logger.info("- REST API: http://localhost:8080/api/capteurs");
        logger.info("- SOAP Service: http://localhost:8085/soap/capteurs");
        logger.info("- TCP Servers: Eau(8082), Déchet(8083), Trafic(8084)");
        logger.info("- RMI Service: rmi://localhost:1099/CapteurRMIService");
        logger.info("- Grafana Dashboard: http://localhost:3000 (admin/admin123)");
        logger.info("- InfluxDB: http://localhost:8086");
        logger.info("- PostgreSQL: localhost:5432/smartcity");
    }
}