// TraficData.java
package com.smartcity.models;

import java.time.LocalDateTime;

public class TraficData extends CapteurData {
    private Integer vehicules;
    private Double vitesseMoyenne;
    private Boolean accident;
    private Boolean congestion;
    private String voie;
    
    public TraficData() {}
    
    public TraficData(String id, String type, LocalDateTime timestamp) {
        super(id, type, timestamp);
    }
    
    // Getters et Setters
    public Integer getVehicules() { return vehicules; }
    public void setVehicules(Integer vehicules) { this.vehicules = vehicules; }
    public Double getVitesseMoyenne() { return vitesseMoyenne; }
    public void setVitesseMoyenne(Double vitesseMoyenne) { this.vitesseMoyenne = vitesseMoyenne; }
    public Boolean getAccident() { return accident; }
    public void setAccident(Boolean accident) { this.accident = accident; }
    public Boolean getCongestion() { return congestion; }
    public void setCongestion(Boolean congestion) { this.congestion = congestion; }
    public String getVoie() { return voie; }
    public void setVoie(String voie) { this.voie = voie; }
}