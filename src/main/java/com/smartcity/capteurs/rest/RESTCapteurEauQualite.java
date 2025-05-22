// RESTCapteurEauQualite.java
package com.smartcity.capteurs.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smartcity.models.EauData;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RESTCapteurEauQualite {
    
    private static final String API_URL = "http://localhost:8080/api/capteurs/eau/qualite";
    private static final Random random = new Random();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final HttpClient httpClient = HttpClient.newHttpClient();
    
    static {
        objectMapper.registerModule(new JavaTimeModule());
    }
    
    public static void main(String[] args) {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        
        scheduler.scheduleAtFixedRate(() -> {
            try {
                EauData data = new EauData();
                data.setId("ph_EAU_015");
                data.setPh(6.8 + random.nextDouble() * 1.4); // pH 6.8 à 8.2
                data.setTemperature(10.0 + random.nextDouble() * 5.0); // 10-15°C
                data.setTurbidite(0.5 + random.nextDouble() * 1.5); // 0.5-2.0 NTU
                data.setUniteTurbidite("NTU");
                data.setTimestamp(LocalDateTime.now());
                
                String jsonData = objectMapper.writeValueAsString(data);
                
                HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(API_URL))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonData))
                    .build();
                
                HttpResponse<String> response = httpClient.send(request, 
                    HttpResponse.BodyHandlers.ofString());
                
                System.out.println("Données qualité eau envoyées - pH: " + 
                    String.format("%.2f", data.getPh()) + ", Réponse: " + response.statusCode());
                
            } catch (Exception e) {
                System.err.println("Erreur envoi données qualité eau: " + e.getMessage());
            }
        }, 0, 5, TimeUnit.MINUTES);
    }
}
