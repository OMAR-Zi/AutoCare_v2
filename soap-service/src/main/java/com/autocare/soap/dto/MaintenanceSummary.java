package com.autocare.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import java.math.BigDecimal;

@XmlRootElement
@XmlAccessorType(XmlAccessType.FIELD)
public class MaintenanceSummary {
    private int vehicleId;
    private String brand;
    private String model;
    private String registrationNumber;
    private int maintenanceCount;
    private BigDecimal totalCost;
    private String mostRecentMaintenanceDate;
    private String mostRecentMaintenanceCategory;

    public MaintenanceSummary() {}

    public MaintenanceSummary(int vehicleId, String brand, String model,
                              String registrationNumber, int maintenanceCount,
                              BigDecimal totalCost, String mostRecentMaintenanceDate,
                              String mostRecentMaintenanceCategory) {
        this.vehicleId = vehicleId;
        this.brand = brand;
        this.model = model;
        this.registrationNumber = registrationNumber;
        this.maintenanceCount = maintenanceCount;
        this.totalCost = totalCost;
        this.mostRecentMaintenanceDate = mostRecentMaintenanceDate;
        this.mostRecentMaintenanceCategory = mostRecentMaintenanceCategory;
    }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public int getMaintenanceCount() { return maintenanceCount; }
    public void setMaintenanceCount(int maintenanceCount) { this.maintenanceCount = maintenanceCount; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public String getMostRecentMaintenanceDate() { return mostRecentMaintenanceDate; }
    public void setMostRecentMaintenanceDate(String mostRecentMaintenanceDate) { this.mostRecentMaintenanceDate = mostRecentMaintenanceDate; }
    public String getMostRecentMaintenanceCategory() { return mostRecentMaintenanceCategory; }
    public void setMostRecentMaintenanceCategory(String mostRecentMaintenanceCategory) { this.mostRecentMaintenanceCategory = mostRecentMaintenanceCategory; }
}
