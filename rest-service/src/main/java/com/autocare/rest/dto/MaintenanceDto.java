package com.autocare.rest.dto;

import com.autocare.core.model.Maintenance;
import com.autocare.rest.exception.ApiException;
import jakarta.ws.rs.core.Response;
import java.math.BigDecimal;
import java.time.LocalDate;

public class MaintenanceDto {
    private Integer id;
    private Integer vehicleId;
    private String category;
    private String description;
    private String maintenanceDate;
    private Integer mileage;
    private BigDecimal cost;
    private Integer nextDueMileage;
    private String nextDueDate;

    public MaintenanceDto() {}

    public MaintenanceDto(Maintenance maintenance) {
        id = maintenance.getId();
        vehicleId = maintenance.getVehicleId();
        category = maintenance.getCategory();
        description = maintenance.getDescription();
        maintenanceDate = maintenance.getMaintenanceDate() == null ? null : maintenance.getMaintenanceDate().toString();
        mileage = maintenance.getMileage();
        cost = maintenance.getCost();
        nextDueMileage = maintenance.getNextDueMileage();
        nextDueDate = maintenance.getNextDueDate() == null ? null : maintenance.getNextDueDate().toString();
    }

    public Maintenance toModel() {
        Maintenance maintenance = new Maintenance();
        maintenance.setId(id);
        maintenance.setVehicleId(vehicleId == null ? 0 : vehicleId);
        maintenance.setCategory(category);
        maintenance.setDescription(description);
        maintenance.setMaintenanceDate(parseDate(maintenanceDate));
        maintenance.setMileage(mileage == null ? -1 : mileage);
        maintenance.setCost(cost);
        maintenance.setNextDueMileage(nextDueMileage);
        maintenance.setNextDueDate(parseDate(nextDueDate));
        return maintenance;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value);
        } catch (java.time.format.DateTimeParseException exception) {
            throw new ApiException(400, "Date must use YYYY-MM-DD format");
        }
    }

    public Integer getId() { return id; } public void setId(Integer id) { this.id = id; }
    public Integer getVehicleId() { return vehicleId; } public void setVehicleId(Integer vehicleId) { this.vehicleId = vehicleId; }
    public String getCategory() { return category; } public void setCategory(String category) { this.category = category; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public String getMaintenanceDate() { return maintenanceDate; } public void setMaintenanceDate(String maintenanceDate) { this.maintenanceDate = maintenanceDate; }
    public Integer getMileage() { return mileage; } public void setMileage(Integer mileage) { this.mileage = mileage; }
    public BigDecimal getCost() { return cost; } public void setCost(BigDecimal cost) { this.cost = cost; }
    public Integer getNextDueMileage() { return nextDueMileage; } public void setNextDueMileage(Integer nextDueMileage) { this.nextDueMileage = nextDueMileage; }
    public String getNextDueDate() { return nextDueDate; } public void setNextDueDate(String nextDueDate) { this.nextDueDate = nextDueDate; }
}
