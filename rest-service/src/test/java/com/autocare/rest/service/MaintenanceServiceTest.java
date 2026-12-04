package com.autocare.rest.service;

import com.autocare.core.dao.MaintenanceDao;
import com.autocare.core.dao.VehicleDao;
import com.autocare.core.model.Maintenance;
import com.autocare.core.model.Vehicle;
import com.autocare.rest.exception.ApiException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaintenanceServiceTest {
    @Test
    void rejectsInvalidCost() {
        MaintenanceService service = new MaintenanceService(new InMemoryMaintenanceDao(), new InMemoryVehicleDao());
        Maintenance maintenance = validMaintenance();
        maintenance.setCost(new BigDecimal("-1.00"));

        ApiException exception = assertThrows(ApiException.class, () -> service.create(maintenance));

        assertEquals(400, exception.getStatus());
    }

    @Test
    void returns404ForMissingVehicle() {
        MaintenanceService service = new MaintenanceService(new InMemoryMaintenanceDao(), new InMemoryVehicleDao());

        ApiException exception = assertThrows(ApiException.class, () -> service.findByVehicleId(99));

        assertEquals(404, exception.getStatus());
    }

    private Maintenance validMaintenance() {
        Maintenance maintenance = new Maintenance();
        maintenance.setVehicleId(1);
        maintenance.setCategory("Oil change");
        maintenance.setDescription("Replace engine oil and filter");
        maintenance.setMaintenanceDate(LocalDate.of(2026, 12, 1));
        maintenance.setMileage(12000);
        maintenance.setCost(new BigDecimal("89.50"));
        return maintenance;
    }

    private static class InMemoryMaintenanceDao implements MaintenanceDao {
        @Override public List<Maintenance> findAll() { return List.of(); }
        @Override public Optional<Maintenance> findById(int id) { return Optional.empty(); }
        @Override public List<Maintenance> findByVehicleId(int vehicleId) { return List.of(); }
        @Override public Maintenance create(Maintenance maintenance) { maintenance.setId(1); return maintenance; }
        @Override public boolean update(Maintenance maintenance) { return false; }
        @Override public boolean deleteById(int id) { return false; }
    }

    private static class InMemoryVehicleDao implements VehicleDao {
        @Override public List<Vehicle> findAll() { return List.of(); }
        @Override public Optional<Vehicle> findById(int id) {
            if (id == 1) {
                Vehicle vehicle = new Vehicle();
                vehicle.setId(1);
                return Optional.of(vehicle);
            }
            return Optional.empty();
        }
        @Override public Vehicle create(Vehicle vehicle) { return vehicle; }
        @Override public boolean update(Vehicle vehicle) { return false; }
        @Override public boolean deleteById(int id) { return false; }
    }
}
