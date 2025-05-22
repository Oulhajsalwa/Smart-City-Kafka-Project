// TCPServerService.java
package com.smartcity.services.tcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smartcity.kafka.KafkaProducerService;
import com.smartcity.models.DechetData;
import com.smartcity.models.EauData;
import com.smartcity.models.TraficData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class TCPServerService {
    
    private static final Logger logger = LoggerFactory.getLogger(TCPServerService.class);
    
    @Autowired
    private KafkaProducerService kafkaProducerService;
    
    @Value("${tcp.eau.port:8082}")
    private int eauPort;
    
    @Value("${tcp.dechet.port:8083}")
    private int dechetPort;
    
    @Value("${tcp.trafic.port:8084}")
    private int traficPort;
    
    private ExecutorService executorService;
    private ObjectMapper objectMapper;
    private volatile boolean running = false;
    
    @PostConstruct
    public void init() {
        executorService = Executors.newCachedThreadPool();
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        
        startServers();
        logger.info("Serveurs TCP démarrés sur les ports: eau={}, dechet={}, trafic={}", 
                   eauPort, dechetPort, traficPort);
    }
    
    @PreDestroy
    public void cleanup() {
        running = false;
        if (executorService != null) {
            executorService.shutdown();
        }
    }
    
    private void startServers() {
        running = true;
        
        // Serveur pour capteurs d'eau
        executorService.submit(() -> startTCPServer(eauPort, "EAU"));
        
        // Serveur pour capteurs de déchets
        executorService.submit(() -> startTCPServer(dechetPort, "DECHET"));
        
        // Serveur pour capteurs de trafic
        executorService.submit(() -> startTCPServer(traficPort, "TRAFIC"));
    }
    
    private void startTCPServer(int port, String type) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            logger.info("Serveur TCP {} démarré sur le port {}", type, port);
            
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    executorService.submit(() -> handleClient(clientSocket, type));
                } catch (IOException e) {
                    if (running) {
                        logger.error("Erreur serveur TCP {} sur port {}", type, port, e);
                    }
                }
            }
        } catch (IOException e) {
            logger.error("Impossible de démarrer le serveur TCP {} sur le port {}", type, port, e);
        }
    }
    
    private void handleClient(Socket clientSocket, String type) {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(clientSocket.getInputStream()))) {
            
            String line;
            while ((line = reader.readLine()) != null && running) {
                processMessage(line, type);
            }
            
        } catch (IOException e) {
            logger.error("Erreur lors de la lecture des données TCP {}", type, e);
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                logger.error("Erreur lors de la fermeture du socket", e);
            }
        }
    }
    
    private void processMessage(String message, String type) {
        try {
            switch (type) {
                case "EAU":
                    processEauMessage(message);
                    break;
                case "DECHET":
                    processDechetMessage(message);
                    break;
                case "TRAFIC":
                    processTraficMessage(message);
                    break;
                default:
                    logger.warn("Type de capteur TCP inconnu: {}", type);
            }
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du message TCP {}: {}", type, message, e);
        }
    }
    
    private void processEauMessage(String message) {
        try {
            // Format attendu: EAU;capteur_1;2.5;4.1 ou JSON
            if (message.startsWith("{")) {
                // Message JSON
                EauData data = objectMapper.readValue(message, EauData.class);
                kafkaProducerService.sendEauData(data);
            } else {
                // Format simple séparé par des points-virgules
                String[] parts = message.split(";");
                if (parts.length >= 3) {
                    EauData data = new EauData();
                    data.setId(parts[1]);
                    data.setType("debit");
                    data.setValeur(Double.parseDouble(parts[2]));
                    data.setUnite("m³/s");
                    data.setTimestamp(LocalDateTime.now());
                    
                    if (parts.length > 3) {
                        data.setLocalisation(new Double[]{
                            Double.parseDouble(parts[3]), 
                            parts.length > 4 ? Double.parseDouble(parts[4]) : 0.0
                        });
                    }
                    
                    kafkaProducerService.sendEauData(data);
                    logger.debug("Données eau reçues via TCP: {}", data.getId());
                }
            }
        } catch (Exception e) {
            logger.error("Erreur traitement message eau TCP: {}", message, e);
        }
    }
    
    private void processDechetMessage(String message) {
        try {
            if (message.startsWith("{")) {
                DechetData data = objectMapper.readValue(message, DechetData.class);
                kafkaProducerService.sendDechetData(data);
            } else {
                // Format: DECHET;capteur_id;remplissage;poids
                String[] parts = message.split(";");
                if (parts.length >= 4) {
                    DechetData data = new DechetData();
                    data.setId(parts[1]);
                    data.setType("remplissage");
                    data.setRemplissage(Double.parseDouble(parts[2]));
                    data.setUnite("%");
                    data.setPoids(Double.parseDouble(parts[3]));
                    data.setUnitePoids("kg");
                    data.setTimestamp(LocalDateTime.now());
                    
                    kafkaProducerService.sendDechetData(data);
                    logger.debug("Données déchet reçues via TCP: {}", data.getId());
                }
            }
        } catch (Exception e) {
            logger.error("Erreur traitement message déchet TCP: {}", message, e);
        }
    }
    
    private void processTraficMessage(String message) {
        try {
            if (message.startsWith("{")) {
                TraficData data = objectMapper.readValue(message, TraficData.class);
                kafkaProducerService.sendTraficData(data);
            } else {
                // Format: TRAFIC;capteur_id;vehicules;congestion;voie
                String[] parts = message.split(";");
                if (parts.length >= 5) {
                    TraficData data = new TraficData();
                    data.setId(parts[1]);
                    data.setType("boucle");
                    data.setVehicules(Integer.parseInt(parts[2]));
                    data.setCongestion(Boolean.parseBoolean(parts[3]));
                    data.setVoie(parts[4]);
                    data.setTimestamp(LocalDateTime.now());
                    
                    kafkaProducerService.sendTraficData(data);
                    logger.debug("Données trafic reçues via TCP: {}", data.getId());
                }
            }
        } catch (Exception e) {
            logger.error("Erreur traitement message trafic TCP: {}", message, e);
        }
    }
}