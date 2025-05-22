// RMICapteurTempElec.java
package com.smartcity.capteurs.rmi;

import com.smartcity.models.EnergieData;
import com.smartcity.services.rmi.CapteurRMIService;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class RMICapteurTempElec {
    
    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 1099;
    private static final Random random = new Random();
    
    public static void main(String[] args) {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        
        scheduler.scheduleAtFixedRate(() -> {
            try {
                Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
                CapteurRMIService rmiService = (CapteurRMIService) registry.lookup("CapteurRMIService");
                
                EnergieData data = new EnergieData();
                data.setId("temp_ELEC_205");
                data.setTemperature(60.0 + random.nextDouble() * 20.0); // 60-80°C
                data.setUniteTemp("°C");
                data.setSeuilCritique(90.0);
                data.setTimestamp(LocalDateTime.now());
                
                String response = rmiService.receiveTemperatureElecData(data);
                System.out.println("Température transformateur envoyée via RMI: " + 
                    String.format("%.1f", data.getTemperature()) + "°C, Réponse: " + response);
                
            } catch (Exception e) {
                System.err.println("Erreur envoi température électrique RMI: " + e.getMessage());
            }
        }, 0, 30, TimeUnit.SECONDS);
    }
}