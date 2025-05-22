// KafkaConsumerService.java
package com.smartcity.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smartcity.analytics.AnalyticsEngine;
import com.smartcity.database.InfluxDBService;
import com.smartcity.models.*;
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
import java.util.Arrays;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class KafkaConsumerService {
    
    private static final Logger logger = LoggerFactory.getLogger(KafkaConsumerService.class);
    
    @Autowired
    private Properties kafkaConsumerProps;
    
    @Autowired
    private InfluxDBService influxDBService;
    
    @Autowired
    private AnalyticsEngine analyticsEngine;
    
    private KafkaConsumer<String, String> consumer;
    private ObjectMapper objectMapper;
    private ExecutorService executorService;
    private volatile boolean running = false;
    
    @PostConstruct
    public void init() {
        consumer = new KafkaConsumer<>(kafkaConsumerProps);
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        executorService = Executors.newSingleThreadExecutor();
        
        // S'abonner aux topics
        consumer.subscribe(Arrays.asList(
            "capteurs-eau", "capteurs-energie", "capteurs-dechet", 
            "capteurs-air", "capteurs-trafic"
        ));
        
        startConsuming();
        logger.info("Kafka Consumer initialisé et démarré");
    }
    
    @PreDestroy
    public void cleanup() {
        running = false;
        if (consumer != null) {
            consumer.close();
        }
        if (executorService != null) {
            executorService.shutdown();
        }
    }
    
    private void startConsuming() {
        running = true;
        executorService.submit(() -> {
            while (running) {
                try {
                    ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
                    
                    for (ConsumerRecord<String, String> record : records) {
                        processMessage(record.topic(), record.value());
                    }
                    
                } catch (Exception e) {
                    logger.error("Erreur lors de la consommation Kafka", e);
                }
            }
        });
    }
    
    private void processMessage(String topic, String message) {
        try {
            switch (topic) {
                case "capteurs-eau":
                    EauData eauData = objectMapper.readValue(message, EauData.class);
                    influxDBService.saveEauData(eauData);
                    analyticsEngine.analyzeEauData(eauData);
                    break;
                    
                case "capteurs-energie":
                    EnergieData energieData = objectMapper.readValue(message, EnergieData.class);
                    influxDBService.saveEnergieData(energieData);
                    analyticsEngine.analyzeEnergieData(energieData);
                    break;
                    
                case "capteurs-dechet":
                    DechetData dechetData = objectMapper.readValue(message, DechetData.class);
                    influxDBService.saveDechetData(dechetData);
                    analyticsEngine.analyzeDechetData(dechetData);
                    break;
                    
                case "capteurs-air":
                    AirData airData = objectMapper.readValue(message, AirData.class);
                    influxDBService.saveAirData(airData);
                    analyticsEngine.analyzeAirData(airData);
                    break;
                    
                case "capteurs-trafic":
                    TraficData traficData = objectMapper.readValue(message, TraficData.class);
                    influxDBService.saveTraficData(traficData);
                    analyticsEngine.analyzeTraficData(traficData);
                    break;
                    
                default:
                    logger.warn("Topic inconnu: {}", topic);
            }
            
        } catch (Exception e) {
            logger.error("Erreur lors du traitement du message du topic {}: {}", topic, e.getMessage());
        }
    }
}