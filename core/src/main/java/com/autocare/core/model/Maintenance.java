package com.autocare.core.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Maintenance {
    private Integer id;
    private int vehicleId;
    private String category;
    private String description;
    private LocalDate maintenanceDate;
    private int mileage;
    private BigDecimal cost;
    private Integer nextDueMileage;
    private LocalDate nextDueDate;

    public Maintenance() {
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public int getVehicleId() { return vehicleId; }
    public void setVehicleId(int vehicleId) { this.vehicleId = vehicleId; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getMaintenanceDate() { return maintenanceDate; }
    public void setMaintenanceDate(LocalDate maintenanceDate) { this.maintenanceDate = maintenanceDate; }

    public int getMileage() { return mileage; }
    public void setMileage(int mileage) { this.mileage = mileage; }

    public BigDecimal getCost() { return cost; }
    public void setCost(BigDecimal cost) { this.cost = cost; }

    public Integer getNextDueMileage() { return nextDueMileage; }
    public void setNextDueMileage(Integer nextDueMileage) { this.nextDueMileage = nextDueMileage; }

    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }
}
