// DechetData.java
package com.smartcity.models;

import java.time.LocalDateTime;

public class DechetData extends CapteurData {
    private Double remplissage;
    private String unite;
    private Double poids;
    private String unitePoids;
    private Double temperature;
    private String uniteTemp;
    private Double seuilAlerte;
    
    public DechetData() {}
    
    public DechetData(String id, String type, LocalDateTime timestamp) {
        super(id, type, timestamp);
    }
    
    // Getters et Setters
    public Double getRemplissage() { return remplissage; }
    public void setRemplissage(Double remplissage) { this.remplissage = remplissage; }
    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
    public Double getPoids() { return poids; }
    public void setPoids(Double poids) { this.poids = poids; }
    public String getUnitePoids() { return unitePoids; }
    public void setUnitePoids(String unitePoids) { this.unitePoids = unitePoids; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public String getUniteTemp() { return uniteTemp; }
    public void setUniteTemp(String uniteTemp) { this.uniteTemp = uniteTemp; }
    public Double getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(Double seuilAlerte) { this.seuilAlerte = seuilAlerte; }
}