// AlerteProcessor.java
package com.smartcity.kafka;

import com.smartcity.database.PostgreSQLService;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.time.Duration;
import java.util.Collections;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class AlerteProcessor {
    
    private static final Logger logger = LoggerFactory.getLogger(AlerteProcessor.class);
    
    @Autowired
    private Properties kafkaConsumerProps;
    
    @Autowired
    private PostgreSQLService postgreSQLService;
    
    private KafkaConsumer<String, String> alerteConsumer;
    private ExecutorService executorService;
    private volatile boolean running = false;
    
    @PostConstruct
    public void init() {
        Properties props = new Properties();
        props.putAll(kafkaConsumerProps);
        props.put("group.id", "alerte-processor");
        
        alerteConsumer = new KafkaConsumer<>(props);
        alerteConsumer.subscribe(Collections.singletonList("alertes"));
        
        executorService = Executors.newSingleThreadExecutor();
        startProcessing();
        
        logger.info("Processeur d'alertes initialisé");
    }
    
    @PreDestroy
    public void cleanup() {
        running = false;
        if (alerteConsumer != null) {
            alerteConsumer.close();
        }
        if (executorService != null) {
            executorService.shutdown();
        }
    }
    
    private void startProcessing() {
        running = true;
        executorService.submit(() -> {
            while (running) {
                try {
                    ConsumerRecords<String, String> records = alerteConsumer.poll(Duration.ofMillis(1000));
                    
                    for (ConsumerRecord<String, String> record : records) {
                        processAlerte(record.value());
                    }
                    
                } catch (Exception e) {
                    logger.error("Erreur lors du traitement des alertes", e);
                }
            }
        });
    }
    
    private void processAlerte(String alerteMessage) {
        try {
            // Traitement des alertes (notification, escalade, etc.)
            logger.info("ALERTE REÇUE: {}", alerteMessage);
            
            // Ici on pourrait ajouter:
            // - Envoi d'emails
            // - Notifications push
            // - Escalade automatique
            // - Intégration avec systèmes externes
            
        } catch (Exception e) {
            logger.error("Erreur lors du traitement de l'alerte: {}", alerteMessage, e);
        }
    }
}