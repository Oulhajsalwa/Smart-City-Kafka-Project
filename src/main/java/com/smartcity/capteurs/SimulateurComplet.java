// SimulateurComplet.java
package com.smartcity.capteurs;
import com.smartcity.capteurs.rest.RESTCapteurEauQualite;
import com.smartcity.capteurs.rmi.RMICapteurTempElec;
import com.smartcity.capteurs.soap.SOAPCapteurEnergie;
import com.smartcity.capteurs.tcp.TCPCapteurEauDebit;
import com.smartcity.capteurs.tcp.TCPCapteurDechet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

public class SimulateurComplet {
    
    public static void main(String[] args) {
        System.out.println("=== DÉMARRAGE SIMULATEUR CAPTEURS VILLE INTELLIGENTE ===");
        
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
        
        // Attendre un peu que les services soient démarrés
        try {
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        // Démarrer tous les simulateurs
        scheduler.submit(() -> {
            try {
                TCPCapteurEauDebit.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Erreur simulateur TCP Eau: " + e.getMessage());
            }
        });
        
        scheduler.submit(() -> {
            try {
                RESTCapteurEauQualite.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Erreur simulateur REST Eau: " + e.getMessage());
            }
        });
        
        scheduler.submit(() -> {
            try {
                SOAPCapteurEnergie.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Erreur simulateur SOAP Énergie: " + e.getMessage());
            }
        });
        
        scheduler.submit(() -> {
            try {
                RMICapteurTempElec.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Erreur simulateur RMI Température: " + e.getMessage());
            }
        });
        
        scheduler.submit(() -> {
            try {
                TCPCapteurDechet.main(new String[]{});
            } catch (Exception e) {
                System.err.println("Erreur simulateur TCP Déchet: " + e.getMessage());
            }
        });
        
        System.out.println("Tous les simulateurs de capteurs ont été démarrés!");
        System.out.println("Appuyez sur Ctrl+C pour arrêter.");
    }
}