package com.autocare.desktop;

import com.autocare.desktop.soap.client.CostSummary;
import com.autocare.desktop.soap.client.MaintenanceCalculationService;
import com.autocare.desktop.soap.client.MaintenanceCalculationService_Service;
import com.autocare.desktop.soap.client.MaintenanceSummary;
import com.autocare.desktop.soap.client.PeriodCostSummary;
import jakarta.xml.ws.BindingProvider;

import java.net.URL;

public class SoapClient {
    private final MaintenanceCalculationService port;

    public SoapClient() {
        String endpoint = System.getProperty("soap.url", "http://localhost:8181/ws/maintenance");
        URL wsdl = SoapClient.class.getResource("/wsdl/maintenance.wsdl");
        MaintenanceCalculationService_Service service = wsdl == null
            ? new MaintenanceCalculationService_Service()
            : new MaintenanceCalculationService_Service(wsdl);
        port = service.getMaintenanceCalculationServicePort();
        ((BindingProvider) port).getRequestContext()
            .put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, endpoint);
    }

    public CostSummary calculateTotalMaintenanceCost(int vehicleId) {
        return port.calculateTotalMaintenanceCost(vehicleId);
    }

    public PeriodCostSummary calculateMaintenanceCostByPeriod(
            int vehicleId, String startDate, String endDate) {
        return port.calculateMaintenanceCostByPeriod(vehicleId, startDate, endDate);
    }

    public MaintenanceSummary generateMaintenanceSummary(int vehicleId) {
        return port.generateMaintenanceSummary(vehicleId);
    }
}
