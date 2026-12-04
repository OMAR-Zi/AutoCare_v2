package com.autocare.rest.dto;

import com.autocare.core.model.Vehicle;

public class VehicleDto {
    private Integer id;
    private String brand;
    private String model;
    private String registrationNumber;
    private Integer year;
    private Integer mileage;
    private String fuelType;
    private String createdAt;

    public VehicleDto() {}

    public VehicleDto(Vehicle vehicle) {
        id = vehicle.getId();
        brand = vehicle.getBrand();
        model = vehicle.getModel();
        registrationNumber = vehicle.getRegistrationNumber();
        year = vehicle.getYear();
        mileage = vehicle.getMileage();
        fuelType = vehicle.getFuelType();
        createdAt = vehicle.getCreatedAt() == null ? null : vehicle.getCreatedAt().toString();
    }

    public Vehicle toModel() {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(id);
        vehicle.setBrand(brand);
        vehicle.setModel(model);
        vehicle.setRegistrationNumber(registrationNumber);
        vehicle.setYear(year == null ? 0 : year);
        vehicle.setMileage(mileage == null ? -1 : mileage);
        vehicle.setFuelType(fuelType);
        return vehicle;
    }

    public Integer getId() { return id; } public void setId(Integer id) { this.id = id; }
    public String getBrand() { return brand; } public void setBrand(String brand) { this.brand = brand; }
    public String getModel() { return model; } public void setModel(String model) { this.model = model; }
    public String getRegistrationNumber() { return registrationNumber; } public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }
    public Integer getYear() { return year; } public void setYear(Integer year) { this.year = year; }
    public Integer getMileage() { return mileage; } public void setMileage(Integer mileage) { this.mileage = mileage; }
    public String getFuelType() { return fuelType; } public void setFuelType(String fuelType) { this.fuelType = fuelType; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
