package com.autocare.rest.service;

import com.autocare.core.dao.MaintenanceDao;
import com.autocare.core.dao.VehicleDao;
import com.autocare.core.dao.JdbcMaintenanceDao;
import com.autocare.core.dao.JdbcVehicleDao;
import com.autocare.core.model.Maintenance;
import com.autocare.rest.exception.ApiException;
import jakarta.ws.rs.core.Response;
import java.util.List;

public class MaintenanceService {
    private final MaintenanceDao maintenanceDao;
    private final VehicleDao vehicleDao;

    public MaintenanceService() {
        this(new JdbcMaintenanceDao(), new JdbcVehicleDao());
    }

    public MaintenanceService(MaintenanceDao maintenanceDao, VehicleDao vehicleDao) {
        this.maintenanceDao = maintenanceDao;
        this.vehicleDao = vehicleDao;
    }

    public List<Maintenance> findAll() { return maintenanceDao.findAll(); }

    public Maintenance findById(int id) {
        return maintenanceDao.findById(id).orElseThrow(() ->
            new ApiException(Response.Status.NOT_FOUND.getStatusCode(), "Maintenance record not found: " + id));
    }

    public List<Maintenance> findByVehicleId(int vehicleId) {
        ensureVehicleExists(vehicleId);
        return maintenanceDao.findByVehicleId(vehicleId);
    }

    public Maintenance create(Maintenance maintenance) {
        validate(maintenance);
        return maintenanceDao.create(maintenance);
    }

    public Maintenance update(int id, Maintenance maintenance) {
        if (maintenance == null)
            badRequest("maintenance record is required");
        findById(id);
        maintenance.setId(id);
        validate(maintenance);
        if (!maintenanceDao.update(maintenance)) {
            throw new ApiException(Response.Status.NOT_FOUND.getStatusCode(), "Maintenance record not found: " + id);
        }
        return maintenanceDao.findById(id).orElse(maintenance);
    }

    public void delete(int id) {
        findById(id);
        if (!maintenanceDao.deleteById(id)) {
            throw new ApiException(Response.Status.NOT_FOUND.getStatusCode(), "Maintenance record not found: " + id);
        }
    }

    private void validate(Maintenance maintenance) {
        if (maintenance == null)
            badRequest("maintenance record is required");
        if (maintenance.getVehicleId() <= 0)
            badRequest("vehicleId is required");
        ensureVehicleExists(maintenance.getVehicleId());
        if (maintenance.getCategory() == null || maintenance.getCategory().isBlank())
            badRequest("category is required");
        if (maintenance.getDescription() == null || maintenance.getDescription().isBlank())
            badRequest("description is required");
        if (maintenance.getMaintenanceDate() == null)
            badRequest("maintenanceDate is required in YYYY-MM-DD format");
        if (maintenance.getMileage() < 0)
            badRequest("mileage must be non-negative");
        if (maintenance.getCost() == null || maintenance.getCost().signum() < 0)
            badRequest("cost must be non-negative");
        if (maintenance.getNextDueMileage() != null && maintenance.getNextDueMileage() < 0)
            badRequest("nextDueMileage must be non-negative");
    }

    private void ensureVehicleExists(int vehicleId) {
        if (vehicleDao.findById(vehicleId).isEmpty()) {
            throw new ApiException(Response.Status.NOT_FOUND.getStatusCode(), "Vehicle not found: " + vehicleId);
        }
    }

    private void badRequest(String message) {
        throw new ApiException(Response.Status.BAD_REQUEST.getStatusCode(), message);
    }
}
