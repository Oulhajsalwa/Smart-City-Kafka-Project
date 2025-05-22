// CapteurRMIService.java
package com.smartcity.services.rmi;

import com.smartcity.models.EnergieData;
import com.smartcity.models.TraficData;
import java.rmi.Remote;
import java.rmi.RemoteException;

public interface CapteurRMIService extends Remote {
    
    String receiveTemperatureElecData(EnergieData data) throws RemoteException;
    
    String receiveTraficCameraData(TraficData data) throws RemoteException;
    
    String getServiceStatus() throws RemoteException;
}