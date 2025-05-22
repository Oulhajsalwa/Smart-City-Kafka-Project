// EnergieData.java
package com.smartcity.models;

import java.time.LocalDateTime;

public class EnergieData extends CapteurData {
    private static final long serialVersionUID = 1L;
    private Double puissance;
    private String unite;
    private Double tension;
    private String uniteTension;
    private Double temperature;
    private String uniteTemp;
    private Double seuilCritique;
    
    public EnergieData() {}
    
    public EnergieData(String id, String type, LocalDateTime timestamp) {
        super(id, type, timestamp);
    }
    
    // Getters et Setters
    public Double getPuissance() { return puissance; }
    public void setPuissance(Double puissance) { this.puissance = puissance; }
    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
    public Double getTension() { return tension; }
    public void setTension(Double tension) { this.tension = tension; }
    public String getUniteTension() { return uniteTension; }
    public void setUniteTension(String uniteTension) { this.uniteTension = uniteTension; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public String getUniteTemp() { return uniteTemp; }
    public void setUniteTemp(String uniteTemp) { this.uniteTemp = uniteTemp; }
    public Double getSeuilCritique() { return seuilCritique; }
    public void setSeuilCritique(Double seuilCritique) { this.seuilCritique = seuilCritique; }
}
