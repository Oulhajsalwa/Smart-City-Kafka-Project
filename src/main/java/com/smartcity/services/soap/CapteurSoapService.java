// CapteurSoapService.java
package com.smartcity.services.soap;

import com.smartcity.models.AirData;
import com.smartcity.models.EnergieData;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService
public interface CapteurSoapService {
    
    @WebMethod
    String receiveEnergieData(@WebParam(name = "energieData") EnergieData data);
    
    @WebMethod
    String receiveAirStationData(@WebParam(name = "airData") AirData data);
    
    @WebMethod
    String getServiceStatus();
}