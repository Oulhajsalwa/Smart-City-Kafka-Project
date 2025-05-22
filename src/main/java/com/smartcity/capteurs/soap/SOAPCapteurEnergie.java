// SOAPCapteurEnergie.java
package com.smartcity.capteurs.soap;

import com.smartcity.models.EnergieData;
import com.smartcity.services.soap.CapteurSoapService;
import javax.xml.namespace.QName;
import jakarta.xml.ws.Service;
import java.net.URL;
import java.time.LocalDateTime;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SOAPCapteurEnergie {
    
    private static final String WSDL_URL = "http://localhost:8085/soap/capteurs?wsdl";
    private static final Random random = new Random();
    
    public static void main(String[] args) {
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        
        scheduler.scheduleAtFixedRate(() -> {
            try {
                URL url = new URL(WSDL_URL);
                QName qname = new QName("http://soap.services.smartcity.com/", 
                                      "CapteurSoapServiceImplService");
                
                Service service = Service.create(url, qname);
                CapteurSoapService soapService = service.getPort(CapteurSoapService.class);
                
                EnergieData data = new EnergieData();
                data.setId("energie_ELEC_101");
                data.setPuissance(1000.0 + random.nextDouble() * 500.0); // 1000-1500 kW
                data.setUnite("kW");
                data.setTension(225.0 + random.nextDouble() * 10.0); // 225-235V
                data.setUniteTension("V");
                data.setTimestamp(LocalDateTime.now());
                
                String response = soapService.receiveEnergieData(data);
                System.out.println("Données énergie envoyées via SOAP - Puissance: " + 
                    String.format("%.0f", data.getPuissance()) + "kW, Réponse: " + response);
                
            } catch (Exception e) {
                System.err.println("Erreur envoi données énergie SOAP: " + e.getMessage());
            }
        }, 0, 15, TimeUnit.SECONDS);
    }
}
