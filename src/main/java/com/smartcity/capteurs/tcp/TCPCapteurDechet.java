// TCPCapteurDechet.java
package com.smartcity.capteurs.tcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.smartcity.models.DechetData;
import java.io.PrintWriter;
import java.net.Socket;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class TCPCapteurDechet {
    
    private static final String SERVER_HOST = "localhost";
    private static final int SERVER_PORT = 8083;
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
                
                DechetData data = new DechetData();
                data.setId("niveau_DECH_501");
                data.setRemplissage(random.nextDouble() * 100.0); // 0-100%
                data.setUnite("%");
                data.setPoids(150.0 + random.nextDouble() * 100.0); // 150-250kg
                data.setUnitePoids("kg");
                data.setTimestamp(LocalDateTime.now());
                
                String jsonData = objectMapper.writeValueAsString(data);
                out.println(jsonData);
                
                System.out.println("Données déchet envoyées: " + 
                    String.format("%.1f", data.getRemplissage()) + "% - " + 
                    String.format("%.1f", data.getPoids()) + "kg");
                
            } catch (Exception e) {
                System.err.println("Erreur envoi données déchet: " + e.getMessage());
            }
        }, 0, 1, TimeUnit.HOURS);
    }
}
