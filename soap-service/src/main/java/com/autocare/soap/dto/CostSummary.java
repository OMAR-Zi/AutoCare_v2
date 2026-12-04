package com.autocare.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class CostSummary {
    private int vehicleId;
    private int maintenanceCount;
    private BigDecimal totalCost;

    public CostSummary() {}

    public CostSummary(int vehicleId, int maintenanceCount, BigDecimal totalCost) {
        this.vehicleId = vehicleId;
        this.maintenanceCount = maintenanceCount;
        this.totalCost = totalCost;
    }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public int getMaintenanceCount() { return maintenanceCount; }
    public void setMaintenanceCount(int maintenanceCount) { this.maintenanceCount = maintenanceCount; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
}
