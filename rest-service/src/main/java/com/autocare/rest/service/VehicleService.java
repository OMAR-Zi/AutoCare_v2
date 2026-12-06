package com.autocare.rest.service;

import com.autocare.core.dao.JdbcVehicleDao;
import com.autocare.core.dao.VehicleDao;
import com.autocare.core.model.Vehicle;
import com.autocare.rest.exception.ApiException;
import jakarta.ws.rs.core.Response;
import java.util.List;

public class VehicleService {
    private final VehicleDao vehicleDao;

    public VehicleService() {
        this(new JdbcVehicleDao());
    }

    public VehicleService(VehicleDao vehicleDao) {
        this.vehicleDao = vehicleDao;
    }

    public List<Vehicle> findAll() {
        return vehicleDao.findAll();
    }

    public Vehicle findById(int id) {
        return vehicleDao.findById(id).orElseThrow(() ->
            new ApiException(Response.Status.NOT_FOUND.getStatusCode(), "Vehicle not found: " + id));
    }

    public Vehicle create(Vehicle vehicle) {
        validate(vehicle);
        return vehicleDao.create(vehicle);
    }

    public Vehicle update(int id, Vehicle vehicle) {
        if (vehicle == null)
            badRequest("vehicle is required");
        findById(id);
        vehicle.setId(id);
        validate(vehicle);
        if (!vehicleDao.update(vehicle)) {
            throw new ApiException(Response.Status.NOT_FOUND.getStatusCode(), "Vehicle not found: " + id);
        }
        return vehicleDao.findById(id).orElse(vehicle);
    }

    public void delete(int id) {
        findById(id);
        if (!vehicleDao.deleteById(id)) {
            throw new ApiException(Response.Status.NOT_FOUND.getStatusCode(), "Vehicle not found: " + id);
        }
    }

    private void validate(Vehicle vehicle) {
        if (vehicle == null)
            badRequest("vehicle is required");
        if (vehicle.getBrand() == null || vehicle.getBrand().isBlank())
            badRequest("brand is required");
        if (vehicle.getModel() == null || vehicle.getModel().isBlank())
            badRequest("model is required");
        if (vehicle.getRegistrationNumber() == null || !vehicle.getRegistrationNumber().matches("[A-Za-z0-9 -]{2,30}"))
            badRequest("registrationNumber must contain 2 to 30 letters, digits, spaces or hyphens");
        if (vehicle.getYear() < 1886 || vehicle.getYear() > 2100)
            badRequest("year must be between 1886 and 2100");
        if (vehicle.getMileage() < 0)
            badRequest("mileage must be non-negative");
        if (!List.of("Petrol", "Diesel", "Hybrid", "Electric").contains(vehicle.getFuelType()))
            badRequest("fuelType must be Petrol, Diesel, Hybrid or Electric");
    }

    private void badRequest(String message) {
        throw new ApiException(Response.Status.BAD_REQUEST.getStatusCode(), message);
    }
}
