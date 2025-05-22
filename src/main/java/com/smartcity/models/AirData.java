
// AirData.java
package com.smartcity.models;

import java.time.LocalDateTime;

public class AirData extends CapteurData {
    private Double pm2_5;
    private Double pm10;
    private Double no2;
    private Double co2;
    private String unite;
    private Double[] position;
    
    public AirData() {}
    
    public AirData(String id, String type, LocalDateTime timestamp) {
        super(id, type, timestamp);
    }
    
    // Getters et Setters
    public Double getPm2_5() { return pm2_5; }
    public void setPm2_5(Double pm2_5) { this.pm2_5 = pm2_5; }
    public Double getPm10() { return pm10; }
    public void setPm10(Double pm10) { this.pm10 = pm10; }
    public Double getNo2() { return no2; }
    public void setNo2(Double no2) { this.no2 = no2; }
    public Double getCo2() { return co2; }
    public void setCo2(Double co2) { this.co2 = co2; }
    public String getUnite() { return unite; }
    public void setUnite(String unite) { this.unite = unite; }
    public Double[] getPosition() { return position; }
    public void setPosition(Double[] position) { this.position = position; }
}