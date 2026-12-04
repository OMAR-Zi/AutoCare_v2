package com.autocare.soap;

import com.autocare.soap.dto.CostSummary;
import com.autocare.soap.dto.PeriodCostSummary;
import com.autocare.soap.dto.MaintenanceSummary;
import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebService;

@WebService(name = "MaintenanceCalculationService", targetNamespace = "http://soap.autocare.com/")
public interface MaintenanceCalculationService {
    @WebMethod
    CostSummary calculateTotalMaintenanceCost(@WebParam(name = "vehicleId") int vehicleId);

    @WebMethod
    PeriodCostSummary calculateMaintenanceCostByPeriod(
        @WebParam(name = "vehicleId") int vehicleId,
        @WebParam(name = "startDate") String startDate,
        @WebParam(name = "endDate") String endDate);

    @WebMethod
    MaintenanceSummary generateMaintenanceSummary(@WebParam(name = "vehicleId") int vehicleId);
}
