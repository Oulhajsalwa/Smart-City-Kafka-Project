// TCPCapteurEauDebit.java
package com.smartcity.capteurs.tcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smartcity.models.EauData;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TCPCapteurEauDebit {
    
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8082;
    private static final Random random = new Random();
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        objectMapper.registerModule(new JavaTimeModule());
    }
    
    public static void main(String[] args) {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        
        scheduler.scheduleAtFixedRate(() -> {
            try (Socket socket = new Socket(SERVER_HOST, SERVER_PORT);
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {
                
                EauData data = new EauData();
                data.setId("debit_EAU_001");
                data.setType("ultrasonique");
                data.setValeur(1.5 + random.nextDouble() * 2.0); // 1.5 à 3.5 m³/s
                data.setUnite("m³/s");
                data.setTimestamp(LocalDateTime.now());
                data.setLocalisation(new Double[]{48.8566, 2.3522});
                
                String jsonData = objectMapper.writeValueAsString(data);
                out.println(jsonData);
                
                System.out.println("Données débit eau envoyées: " + data.getValeur() + " m³/s");
                
            } catch (Exception e) {
                System.err.println("Erreur envoi données débit eau: " + e.getMessage());
            }
        }, 0, 10, TimeUnit.SECONDS);
    }
}
