// EauData.java
package com.smartcity.models;

import java.time.LocalDateTime;

public class EauData extends CapteurData {
    private Double valeur;
    private String unite;
    private Double[] localisation;
    private Double ph;
    private Double temperature;
    private Double turbidite;
    private String uniteTurbidite;
    
    public EauData() {}
    
    public EauData(String id, String type, LocalDateTime timestamp) {
        super(id, type, timestamp);
    }
    
    // Getters et Setters
    public Double getValeur() { return valeur; }
    public void setValeur(Double valeur) { this.valeur = valeur; }
    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
    public Double[] getLocalisation() { return localisation; }
    public void setLocalisation(Double[] localisation) { this.localisation = localisation; }
    public Double getPh() { return ph; }
    public void setPh(Double ph) { this.ph = ph; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Double getTurbidite() { return turbidite; }
    public void setTurbidite(Double turbidite) { this.turbidite = turbidite; }
    public String getUniteTurbidite() { return uniteTurbidite; }
    public void setUniteTurbidite(String uniteTurbidite) { this.uniteTurbidite = uniteTurbidite; }
}