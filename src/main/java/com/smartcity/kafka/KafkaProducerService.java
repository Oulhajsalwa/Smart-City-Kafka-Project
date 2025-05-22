package com.smartcity.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class KafkaProducerService {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaProducerService.class);
    
    @Autowired
    private Properties kafkaProducerProps;
    
    private volatile KafkaProducer<String, String> producer;
    private ObjectMapper objectMapper;
    private final AtomicBoolean isRunning = new AtomicBoolean(true);
    
    @PostConstruct
    public void init() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        initializeProducer();
        logger.info("Kafka Producer initialisé");
    }
    
    private synchronized void initializeProducer() {
        if (producer == null) {
            producer = new KafkaProducer<>(kafkaProducerProps);
        }
    }
    
    @PreDestroy
    public void cleanup() {
        isRunning.set(false);
        if (producer != null) {
            try {
                producer.close();
                logger.info("Kafka Producer fermé proprement");
            } catch (Exception e) {
                logger.error("Erreur lors de la fermeture du producer Kafka", e);
            }
        }
    }
    
    public void sendData(String topic, Object data) {
        if (!isRunning.get()) {
            logger.warn("Tentative d'envoi alors que le service est en cours d'arrêt");
            return;
        }
        
        try {
            // Check if producer is still active
            if (producer == null) {
                initializeProducer();
            }
            
            String jsonData = objectMapper.writeValueAsString(data);
            ProducerRecord<String, String> record = new ProducerRecord<>(topic, jsonData);
            
            producer.send(record, (metadata, exception) -> {
                if (exception != null) {
                    logger.error("Erreur envoi vers Kafka topic {}: {}", topic, exception.getMessage());
                    // Handle producer failure - might need to recreate it
                    if (exception instanceof IllegalStateException) {
                        synchronized (this) {
                            if (producer != null) {
                                try {
                                    producer.close();
                                } catch (Exception e) {
                                    logger.error("Erreur lors de la fermeture du producer défectueux", e);
                                }
                                producer = null;
                            }
                        }
                    }
                } else {
                    logger.debug("Message envoyé vers {} - partition: {}, offset: {}", 
                               topic, metadata.partition(), metadata.offset());
                }
            });
            
        } catch (Exception e) {
            logger.error("Erreur lors de la sérialisation des données pour Kafka", e);
            if (e instanceof IllegalStateException) {
                // Producer is in bad state, reset it
                synchronized (this) {
                    if (producer != null) {
                        try {
                            producer.close();
                        } catch (Exception ex) {
                            logger.error("Erreur lors de la fermeture du producer défectueux", ex);
                        }
                        producer = null;
                    }
                }
            }
        }
    }
    
    public void sendEauData(Object data) {
        sendData("capteurs-eau", data);
    }
    
    public void sendEnergieData(Object data) {
        sendData("capteurs-energie", data);
    }
    
    public void sendDechetData(Object data) {
        sendData("capteurs-dechet", data);
    }
    
    public void sendAirData(Object data) {
        sendData("capteurs-air", data);
    }
    
    public void sendTraficData(Object data) {
        sendData("capteurs-trafic", data);
    }
    
    public void sendAlerte(String message) {
        sendData("alertes", message);
    }
}